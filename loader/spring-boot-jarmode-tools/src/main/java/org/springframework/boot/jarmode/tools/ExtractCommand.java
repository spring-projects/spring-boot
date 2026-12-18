/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.jarmode.tools.JarStructure.Entry;
import org.springframework.boot.jarmode.tools.JarStructure.Entry.Type;
import org.springframework.boot.loader.jarmode.JarModeErrorException;
import org.springframework.util.Assert;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

/**
 * The {@code 'extract'} tools command.
 *
 * @author Moritz Halbritter
 * @author Dongliang Xie
 * @author Danish Nawab
 * @author Xinwei Zhang
 */
class ExtractCommand extends Command {

	/**
	 * Option to create a launcher.
	 */
	static final Option LAUNCHER_OPTION = Option.flag("launcher", "Whether to extract the Spring Boot launcher");

	/**
	 * Option to extract layers.
	 */
	static final Option LAYERS_OPTION = Option.of("layers", "string list", "Layers to extract", true);

	/**
	 * Option to specify the destination to write to.
	 */
	static final Option DESTINATION_OPTION = Option.of("destination", "string",
			"Directory to extract files to. Defaults to a directory named after the uber JAR (without the file extension)");

	/**
	 * Option to ignore non-empty directory error.
	 */
	static final Option FORCE_OPTION = Option.flag("force", "Whether to ignore non-empty directories, extract anyway");

	private static final Option LIBRARIES_DIRECTORY_OPTION = Option.of("libraries", "string",
			"Name of the libraries directory. Only applicable when not using --launcher. Defaults to lib/");

	private static final Option APPLICATION_FILENAME_OPTION = Option.of("application-filename", "string",
			"Name of the application JAR file. Only applicable when not using --launcher. Defaults to the uber JAR filename, with the extension replaced by .jar");

	private static final String META_INF_DIRECTORY = "META-INF/";

	private final Context context;

	private final @Nullable Layers layers;

	private final Directories directories = new Directories();

	ExtractCommand(Context context) {
		this(context, null);
	}

	ExtractCommand(Context context, @Nullable Layers layers) {
		super("extract", "Extract the contents from the jar", Options.of(LAUNCHER_OPTION, LAYERS_OPTION,
				DESTINATION_OPTION, LIBRARIES_DIRECTORY_OPTION, APPLICATION_FILENAME_OPTION, FORCE_OPTION),
				Parameters.none());
		this.context = context;
		this.layers = layers;
	}

	@Override
	void run(PrintStream out, Map<Option, @Nullable String> options, List<String> parameters) {
		try {
			checkJarCompatibility();
			File destination = getDestination(options);
			checkDirectoryIsEmpty(options, destination);
			FileResolver fileResolver = getFileResolver(destination, options);
			fileResolver.createDirectories();
			if (options.containsKey(LAUNCHER_OPTION)) {
				extractArchive(fileResolver);
			}
			else {
				JarStructure jarStructure = getJarStructure();
				extractLibraries(fileResolver, jarStructure, options);
				createApplication(jarStructure, fileResolver, options);
			}
			this.directories.applyTimeAttributes(getManifestEntry());
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	private static void checkDirectoryIsEmpty(Map<Option, @Nullable String> options, File destination) {
		if (options.containsKey(FORCE_OPTION)) {
			return;
		}
		if (!destination.exists()) {
			return;
		}
		if (!destination.isDirectory()) {
			throw new JarModeErrorException(destination.getAbsoluteFile() + " already exists and is not a directory");
		}
		File[] files = destination.listFiles();
		if (files != null && files.length > 0) {
			throw new JarModeErrorException(destination.getAbsoluteFile() + " already exists and is not empty");
		}
	}

	private void checkJarCompatibility() throws IOException {
		File file = this.context.getArchiveFile();
		if (file.isDirectory()) {
			return;
		}
		try (ZipInputStream stream = new ZipInputStream(new FileInputStream(file))) {
			ZipEntry entry = stream.getNextEntry();
			if (entry == null) {
				throw new JarModeErrorException(
						"File '%s' is not compatible; ensure jar file is valid and launch script is not enabled"
							.formatted(file));
			}
		}
	}

	private void extractLibraries(FileResolver fileResolver, JarStructure jarStructure,
			Map<Option, @Nullable String> options) throws IOException {
		String librariesDirectory = getLibrariesDirectory(options);
		extractArchive(fileResolver, (jarEntry) -> {
			Entry entry = jarStructure.resolve(jarEntry);
			if (entry != null && entry.type() == Type.LIBRARY) {
				return librariesDirectory + entry.location();
			}
			return null;
		});
	}

	private static String getLibrariesDirectory(Map<Option, @Nullable String> options) {
		String libraryDirectory = options.get(LIBRARIES_DIRECTORY_OPTION);
		if (libraryDirectory != null) {
			if (libraryDirectory.endsWith("/")) {
				return libraryDirectory;
			}
			return libraryDirectory + "/";
		}
		return "lib/";
	}

	private FileResolver getFileResolver(File destination, Map<Option, @Nullable String> options) {
		String applicationFilename = getApplicationFilename(options);
		if (!options.containsKey(LAYERS_OPTION)) {
			return new NoLayersFileResolver(destination, applicationFilename);
		}
		Layers layers = getLayers();
		Set<String> layersToExtract = StringUtils.commaDelimitedListToSet(options.get(LAYERS_OPTION));
		return new LayersFileResolver(destination, layers, layersToExtract, applicationFilename, this.directories);
	}

	private File getDestination(Map<Option, @Nullable String> options) {
		String value = options.get(DESTINATION_OPTION);
		File source = this.context.getArchiveFile();
		if (source.isDirectory() && value == null) {
			throw new JarModeErrorException("The --destination option is required when extracting an unpacked archive");
		}
		if (value != null) {
			File destination = new File(value);
			if (!destination.isAbsolute()) {
				destination = new File(this.context.getWorkingDir(), destination.getPath());
			}
			if (source.isDirectory()) {
				try {
					Path destinationPath = destination.getCanonicalFile().toPath();
					Path sourcePath = source.getCanonicalFile().toPath();
					if (destinationPath.startsWith(sourcePath) || sourcePath.startsWith(destinationPath)) {
						throw new JarModeErrorException("Destination must not overlap the source archive");
					}
				}
				catch (IOException ex) {
					throw new UncheckedIOException(ex);
				}
			}
			return destination;
		}
		return new File(this.context.getWorkingDir(), stripExtension(this.context.getArchiveFile().getName()));
	}

	private static String stripExtension(String name) {
		if (name.toLowerCase(Locale.ROOT).endsWith(".jar") || name.toLowerCase(Locale.ROOT).endsWith(".war")) {
			return name.substring(0, name.length() - 4);
		}
		return name;
	}

	private JarStructure getJarStructure() {
		IndexedJarStructure jarStructure = IndexedJarStructure.get(this.context.getArchiveFile());
		Assert.state(jarStructure != null, "Couldn't read classpath index");
		return jarStructure;
	}

	private void extractArchive(FileResolver fileResolver) throws IOException {
		extractArchive(fileResolver, JarEntry::getName);
	}

	private void extractArchive(FileResolver fileResolver, EntryNameTransformer entryNameTransformer)
			throws IOException {
		withJarEntries(this.context.getArchiveFile(), (stream, jarEntry) -> {
			if (jarEntry.isDirectory()) {
				return;
			}
			String name = entryNameTransformer.getName(jarEntry);
			if (name == null) {
				return;
			}
			File file = fileResolver.resolve(jarEntry, name);
			if (file != null) {
				extractEntry(stream, jarEntry, file);
			}
		});
	}

	private Layers getLayers() {
		return (this.layers != null) ? this.layers : Layers.get(this.context);
	}

	private void createApplication(JarStructure jarStructure, FileResolver fileResolver,
			Map<Option, @Nullable String> options) throws IOException {
		File file = fileResolver.resolveApplication();
		if (file == null) {
			return;
		}
		String librariesDirectory = getLibrariesDirectory(options);
		Manifest manifest = jarStructure.createLauncherManifest((library) -> librariesDirectory + library);
		this.directories.create(file.getParentFile());
		try (JarOutputStream output = new JarOutputStream(new FileOutputStream(file))) {
			Set<String> writtenEntries = new HashSet<>();
			ManifestWriter manifestWriter = (sourceManifestEntry) -> {
				JarEntry entry = createJarEntry(JarFile.MANIFEST_NAME, sourceManifestEntry);
				output.putNextEntry(createJarEntry(META_INF_DIRECTORY, entry));
				output.closeEntry();
				writtenEntries.add(META_INF_DIRECTORY);
				output.putNextEntry(entry);
				manifest.write(new BufferedOutputStream(output));
				output.closeEntry();
			};
			EnumSet<Type> allowedTypes = EnumSet.of(Type.APPLICATION_CLASS_OR_RESOURCE, Type.META_INF,
					Type.WEB_RESOURCE);
			withJarEntries(this.context.getArchiveFile(), manifestWriter, ((stream, jarEntry) -> {
				Entry entry = jarStructure.resolve(jarEntry);
				if (entry != null && allowedTypes.contains(entry.type()) && StringUtils.hasLength(entry.location())) {
					if (entry.type() == Type.WEB_RESOURCE) {
						writeParentDirectories(output, writtenEntries, entry.location(), jarEntry);
					}
					JarEntry newJarEntry = createJarEntry(entry.location(), jarEntry);
					if (writtenEntries.add(newJarEntry.getName())) {
						output.putNextEntry(newJarEntry);
						StreamUtils.copy(stream, output);
						output.closeEntry();
					}
					else {
						if (!newJarEntry.isDirectory()) {
							throw new JarModeErrorException("Duplicate jar entry '%s' from original location '%s'"
								.formatted(newJarEntry.getName(), entry.originalLocation()));
						}
					}
				}
			}));
		}
		copyTimestamps(this.context.getArchiveFile(), file);
	}

	private void writeParentDirectories(JarOutputStream output, Set<String> writtenEntries, String location,
			JarEntry originalEntry) throws IOException {
		int index = location.indexOf('/');
		while (index != -1 && index < location.length() - 1) {
			String directory = location.substring(0, index + 1);
			if (writtenEntries.add(directory)) {
				output.putNextEntry(createJarEntry(directory, originalEntry));
				output.closeEntry();
			}
			index = location.indexOf('/', index + 1);
		}
	}

	private void copyTimestamps(File source, File destination) throws IOException {
		BasicFileAttributes sourceAttributes = Files.getFileAttributeView(source.toPath(), BasicFileAttributeView.class)
			.readAttributes();
		Files.getFileAttributeView(destination.toPath(), BasicFileAttributeView.class)
			.setTimes(sourceAttributes.lastModifiedTime(), sourceAttributes.lastAccessTime(),
					sourceAttributes.creationTime());
	}

	private String getApplicationFilename(Map<Option, @Nullable String> options) {
		String value = options.get(APPLICATION_FILENAME_OPTION);
		if (value != null) {
			return value;
		}
		File archiveFile = this.context.getArchiveFile();
		if (archiveFile.isDirectory() || ArchiveType.of(archiveFile) == ArchiveType.WAR) {
			return stripExtension(archiveFile.getName()) + ".jar";
		}
		return archiveFile.getName();
	}

	private void extractEntry(InputStream stream, JarEntry entry, File file) throws IOException {
		this.directories.create(file.getParentFile());
		try (OutputStream out = new FileOutputStream(file)) {
			StreamUtils.copy(stream, out);
		}
		copyTimeAttributes(entry, file);
	}

	private static void copyTimeAttributes(JarEntry entry, File file) {
		try {
			Files.getFileAttributeView(file.toPath(), BasicFileAttributeView.class)
				.setTimes(getLastModifiedTime(entry), getLastAccessTime(entry), getCreationTime(entry));
		}
		catch (IOException ex) {
			// File system does not support setting time attributes. Continue.
		}
	}

	private @Nullable JarEntry getManifestEntry() throws IOException {
		try (ArchiveContent jarFile = new ArchiveContent(this.context.getArchiveFile())) {
			return jarFile.getEntry(JarFile.MANIFEST_NAME);
		}
	}

	private static JarEntry createJarEntry(String location, @Nullable JarEntry originalEntry) {
		JarEntry entry = new JarEntry(location);
		if (originalEntry != null) {
			copyFileTime(getLastModifiedTime(originalEntry), entry::setLastModifiedTime);
			copyFileTime(getLastAccessTime(originalEntry), entry::setLastAccessTime);
			copyFileTime(getCreationTime(originalEntry), entry::setCreationTime);
		}
		return entry;
	}

	private static void copyFileTime(@Nullable FileTime fileTime, Consumer<FileTime> setter) {
		if (fileTime != null) {
			setter.accept(fileTime);
		}
	}

	private static @Nullable FileTime getCreationTime(JarEntry entry) {
		return (entry.getCreationTime() != null) ? entry.getCreationTime() : entry.getLastModifiedTime();
	}

	private static @Nullable FileTime getLastAccessTime(JarEntry entry) {
		return (entry.getLastAccessTime() != null) ? entry.getLastAccessTime() : getLastModifiedTime(entry);
	}

	private static @Nullable FileTime getLastModifiedTime(JarEntry entry) {
		return (entry.getLastModifiedTime() != null) ? entry.getLastModifiedTime() : entry.getCreationTime();
	}

	private static void withJarEntries(File file, ThrowingConsumer callback) throws IOException {
		withJarEntries(file, null, callback);
	}

	private static void withJarEntries(File file, @Nullable ManifestWriter manifestWriter, ThrowingConsumer callback)
			throws IOException {
		try (ArchiveContent jarFile = new ArchiveContent(file)) {
			if (manifestWriter != null) {
				manifestWriter.writeManifest(jarFile.getEntry(JarFile.MANIFEST_NAME));
			}
			jarFile.forEach(callback::accept);
		}
	}

	private static File assertFileIsContainedInDirectory(File directory, File file, String name) throws IOException {
		Path canonicalOutputPath = directory.getCanonicalFile().toPath();
		Path canonicalEntryPath = file.getCanonicalFile().toPath();
		Assert.state(isFileContainedInDirectory(canonicalOutputPath, canonicalEntryPath),
				() -> "Entry '%s' would be written to '%s'. This is outside the output location of '%s'. Verify the contents of your archive."
					.formatted(name, canonicalEntryPath, canonicalOutputPath));
		return file;
	}

	private static boolean isFileContainedInDirectory(Path directory, Path file) {
		return !file.equals(directory) && file.startsWith(directory);
	}

	@FunctionalInterface
	private interface EntryNameTransformer {

		@Nullable String getName(JarEntry entry);

	}

	@FunctionalInterface
	private interface ManifestWriter {

		void writeManifest(@Nullable JarEntry sourceManifestEntry) throws IOException;

	}

	@FunctionalInterface
	private interface ThrowingConsumer {

		void accept(InputStream stream, JarEntry entry) throws IOException;

	}

	private interface FileResolver {

		/**
		 * Creates needed directories.
		 * @throws IOException if something went wrong
		 */
		void createDirectories() throws IOException;

		/**
		 * Resolves the given {@link JarEntry} to a file.
		 * @param entry the jar entry
		 * @param newName the new name of the file
		 * @return file where the contents should be written or {@code null} if this entry
		 * should be skipped
		 * @throws IOException if something went wrong
		 */
		default @Nullable File resolve(JarEntry entry, String newName) throws IOException {
			return resolve(entry.getName(), newName);
		}

		/**
		 * Resolves the given name to a file.
		 * @param originalName the original name of the file
		 * @param newName the new name of the file
		 * @return file where the contents should be written or {@code null} if this name
		 * should be skipped
		 * @throws IOException if something went wrong
		 */
		@Nullable File resolve(String originalName, String newName) throws IOException;

		/**
		 * Resolves the file for the application.
		 * @return the file for the application or {@code null} if the application should
		 * be skipped
		 * @throws IOException if something went wrong
		 */
		@Nullable File resolveApplication() throws IOException;

	}

	private static final class NoLayersFileResolver implements FileResolver {

		private final File directory;

		private final String applicationFilename;

		private NoLayersFileResolver(File directory, String applicationFilename) {
			this.directory = directory;
			this.applicationFilename = applicationFilename;
		}

		@Override
		public void createDirectories() {
		}

		@Override
		public File resolve(String originalName, String newName) throws IOException {
			return assertFileIsContainedInDirectory(this.directory, new File(this.directory, newName), newName);
		}

		@Override
		public File resolveApplication() throws IOException {
			return resolve(this.applicationFilename, this.applicationFilename);
		}

	}

	private static final class LayersFileResolver implements FileResolver {

		private final Directories directories;

		private final Layers layers;

		private final Set<String> layersToExtract;

		private final File directory;

		private final String applicationFilename;

		LayersFileResolver(File directory, Layers layers, Set<String> layersToExtract, String applicationFilename,
				Directories directories) {
			this.directories = directories;
			this.layers = layers;
			this.layersToExtract = layersToExtract;
			this.directory = directory;
			this.applicationFilename = applicationFilename;
		}

		@Override
		public void createDirectories() throws IOException {
			for (String layer : this.layers) {
				if (shouldExtractLayer(layer)) {
					this.directories.create(getLayerDirectory(layer));
				}
			}
		}

		@Override
		public @Nullable File resolve(String originalName, String newName) throws IOException {
			String layer = this.layers.getLayer(originalName);
			if (shouldExtractLayer(layer)) {
				File layerDirectory = getLayerDirectory(layer);
				return assertFileIsContainedInDirectory(layerDirectory, new File(layerDirectory, newName), newName);
			}
			return null;
		}

		@Override
		public @Nullable File resolveApplication() throws IOException {
			String layer = this.layers.getApplicationLayerName();
			if (shouldExtractLayer(layer)) {
				File layerDirectory = getLayerDirectory(layer);
				return assertFileIsContainedInDirectory(layerDirectory,
						new File(layerDirectory, this.applicationFilename), this.applicationFilename);
			}
			return null;
		}

		private File getLayerDirectory(String layer) throws IOException {
			return assertLayerDirectoryLocation(new File(this.directory, layer), layer);
		}

		private boolean shouldExtractLayer(String layer) {
			return this.layersToExtract.isEmpty() || this.layersToExtract.contains(layer);
		}

		private File assertLayerDirectoryLocation(File layerDirectory, String layerName) throws IOException {
			Path canonicalOutputPath = this.directory.getCanonicalFile().toPath();
			Path canonicalLayerPath = layerDirectory.getCanonicalFile().toPath();
			Assert.state(isFileContainedInDirectory(canonicalOutputPath, canonicalLayerPath),
					() -> "Layer '%s' would be written to '%s'. This is outside the output location of '%s'. Verify the contents of your archive."
						.formatted(layerName, canonicalLayerPath, canonicalOutputPath));
			return layerDirectory;
		}

	}

	/**
	 * Keep track of directories that have been created.
	 */
	private static final class Directories {

		private final Set<File> created = new LinkedHashSet<>();

		void create(File directory) throws IOException {
			if (directory.exists()) {
				return;
			}
			List<File> missing = new ArrayList<>();
			File candidate = directory;
			while (candidate != null && !candidate.exists()) {
				missing.add(candidate);
				candidate = candidate.getParentFile();
			}
			if (!directory.mkdirs()) {
				throw new IOException("Unable to create directory " + directory);
			}
			this.created.addAll(missing);
		}

		void applyTimeAttributes(@Nullable JarEntry entry) {
			if (entry != null) {
				for (File directory : this.created) {
					copyTimeAttributes(entry, directory);
				}
			}
		}

	}

}
