/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.springframework.boot.loader.jarmode.JarModeErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link ExtractCommand}.
 *
 * @author Moritz Halbritter
 * @author Dongliang Xie
 * @author Danish Nawab
 */
class ExtractCommandTests extends AbstractJarModeTests {

	private static final Instant CREATION_TIME = Instant.parse("2020-01-01T00:00:00Z");

	private static final Instant LAST_MODIFIED_TIME = Instant.parse("2021-01-01T00:00:00Z");

	private static final Instant LAST_ACCESS_TIME = Instant.parse("2022-01-01T00:00:00Z");

	private Manifest manifest;

	private File archive;

	@BeforeEach
	void setUp() throws IOException {
		this.manifest = createManifest("Spring-Boot-Classpath-Index: BOOT-INF/classpath.idx",
				"Spring-Boot-Lib: BOOT-INF/lib/", "Spring-Boot-Classes: BOOT-INF/classes/",
				"Start-Class: org.example.Main", "Spring-Boot-Layers-Index: BOOT-INF/layers.idx",
				"Some-Attribute: Some-Value");
		this.archive = createArchive(this.manifest, CREATION_TIME, LAST_MODIFIED_TIME, LAST_ACCESS_TIME,
				"BOOT-INF/classpath.idx", "/jar-contents/classpath.idx", "BOOT-INF/layers.idx",
				"/jar-contents/layers.idx", "BOOT-INF/lib/dependency-1.jar", "/jar-contents/dependency-1",
				"BOOT-INF/lib/dependency-2.jar", "/jar-contents/dependency-2", "BOOT-INF/lib/dependency-3-SNAPSHOT.jar",
				"/jar-contents/dependency-3-SNAPSHOT", "org/springframework/boot/loader/launch/JarLauncher.class",
				"/jar-contents/JarLauncher", "BOOT-INF/classes/application.properties",
				"/jar-contents/application.properties", "META-INF/build-info.properties",
				"/jar-contents/build-info.properties");
	}

	private File file(String name) {
		return new File(this.tempDir, name);
	}

	private TestPrintStream run(File archive, String... args) {
		return runCommand(ExtractCommand::new, archive, args);
	}

	private static void fileTimeAttributes(File file) {
		try {
			BasicFileAttributes basicAttributes = Files
				.getFileAttributeView(file.toPath(), BasicFileAttributeView.class)
				.readAttributes();
			assertThat(basicAttributes.lastModifiedTime().toInstant().truncatedTo(ChronoUnit.SECONDS))
				.as("last modified time")
				.isEqualTo(LAST_MODIFIED_TIME.truncatedTo(ChronoUnit.SECONDS));
		}
		catch (IOException ex) {
			throw new RuntimeException(ex);
		}
	}

	@Nested
	class Extract {

		@Test
		void extractLibrariesAndCreatesApplication() throws IOException {
			run(ExtractCommandTests.this.archive);
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("test/lib/dependency-1.jar")
				.contains("test/lib/dependency-2.jar")
				.contains("test/lib/dependency-3-SNAPSHOT.jar")
				.contains("test/test.jar")
				.doesNotContain("test/org/springframework/boot/loader/launch/JarLauncher.class");
		}

		@Test
		void extractLibrariesAndCreatesApplicationInDestination() throws IOException {
			run(ExtractCommandTests.this.archive, "--destination", file("out").getAbsolutePath());
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("out/lib/dependency-1.jar")
				.contains("out/lib/dependency-2.jar")
				.contains("out/lib/dependency-3-SNAPSHOT.jar")
				.contains("out/test.jar");
		}

		@Test
		void applicationNameAndLibrariesDirectoriesCanBeCustomized() throws IOException {
			run(ExtractCommandTests.this.archive, "--application-filename", "application-customized.jar", "--libraries",
					"dependencies");
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("test/dependencies/dependency-1.jar")
				.contains("test/dependencies/dependency-2.jar")
				.contains("test/dependencies/dependency-3-SNAPSHOT.jar");
			File application = file("test/application-customized.jar");
			assertThat(application).exists();
			Map<String, String> attributes = getJarManifestAttributes(application);
			assertThat(attributes).containsEntry("Class-Path",
					"dependencies/dependency-1.jar dependencies/dependency-2.jar dependencies/dependency-3-SNAPSHOT.jar");
		}

		@Test
		void applicationContainsManifestEntries() throws IOException {
			run(ExtractCommandTests.this.archive);
			File application = file("test/test.jar");
			Map<String, String> attributes = getJarManifestAttributes(application);
			assertThat(attributes).containsEntry("Main-Class", "org.example.Main")
				.containsEntry("Class-Path", "lib/dependency-1.jar lib/dependency-2.jar lib/dependency-3-SNAPSHOT.jar")
				.containsEntry("Some-Attribute", "Some-Value")
				.doesNotContainKeys("Start-Class", "Spring-Boot-Classes", "Spring-Boot-Lib",
						"Spring-Boot-Classpath-Index", "Spring-Boot-Layers-Index");
		}

		@Test
		void shouldWriteMetaInfDirectoryBeforeManifest() throws IOException {
			run(ExtractCommandTests.this.archive);
			assertThat(getJarEntryNames(file("test/test.jar"))).startsWith("META-INF/", "META-INF/MANIFEST.MF");
		}

		@Test
		void applicationContainsApplicationClassesAndResources() throws IOException {
			run(ExtractCommandTests.this.archive);
			File application = file("test/test.jar");
			List<String> entryNames = getJarEntryNames(application);
			assertThat(entryNames).contains("application.properties");
		}

		@Test
		void appliesFileTimes() {
			run(ExtractCommandTests.this.archive);
			assertThat(file("test/lib/dependency-1.jar")).exists().satisfies(ExtractCommandTests::fileTimeAttributes);
			assertThat(file("test/lib/dependency-2.jar")).exists().satisfies(ExtractCommandTests::fileTimeAttributes);
			assertThat(file("test/lib/dependency-3-SNAPSHOT.jar")).exists()
				.satisfies(ExtractCommandTests::fileTimeAttributes);
			assertThat(file("test/test.jar")).exists()
				.satisfies(ExtractCommandTests::fileTimeAttributes)
				.satisfies(this::entryTimeAttributes);
		}

		@Test
		void appliesFileTimesToCreatedDirectories() {
			run(ExtractCommandTests.this.archive);
			assertThat(file("test")).isDirectory().satisfies(ExtractCommandTests::fileTimeAttributes);
			assertThat(file("test/lib")).isDirectory().satisfies(ExtractCommandTests::fileTimeAttributes);
		}

		@Test
		void doesNotApplyFileTimesToExistingDirectories() throws IOException {
			File destination = file("out");
			Files.createDirectories(destination.toPath());
			run(ExtractCommandTests.this.archive, "--destination", destination.getAbsolutePath());
			assertThat(Files.getLastModifiedTime(destination.toPath())).isNotEqualTo(FileTime.from(LAST_MODIFIED_TIME));
			assertThat(file("out/lib")).isDirectory().satisfies(ExtractCommandTests::fileTimeAttributes);
		}

		private void entryTimeAttributes(File file) {
			try {
				try (ZipFile archiveZipFile = new ZipFile(ExtractCommandTests.this.archive)) {
					try (ZipFile zipFile = new ZipFile(file)) {
						Enumeration<? extends ZipEntry> entries = zipFile.entries();
						while (entries.hasMoreElements()) {
							ZipEntry entry = entries.nextElement();
							ZipEntry archiveEntry = archiveZipFile.getEntry(entry.getName());
							if (archiveEntry != null) {
								assertThat(entry.getLastModifiedTime()).isEqualTo(archiveEntry.getLastModifiedTime());
								assertThat(entry.getLastAccessTime()).isEqualTo(archiveEntry.getLastAccessTime());
								assertThat(entry.getCreationTime()).isEqualTo(archiveEntry.getCreationTime());
							}
						}
					}
				}
			}
			catch (IOException ex) {
				throw new RuntimeException(ex);
			}
		}

		@Test
		void applicationDoesntContainLibraries() throws IOException {
			run(ExtractCommandTests.this.archive);
			File application = file("test/test.jar");
			List<String> entryNames = getJarEntryNames(application);
			assertThat(entryNames).doesNotContain("BOOT-INF/lib/dependency-1.jar", "BOOT-INF/lib/dependency-2.jar");
		}

		@Test
		void failsOnIncompatibleJar() throws IOException {
			File file = file("empty.jar");
			try (FileWriter writer = new FileWriter(file)) {
				writer.write("text");
			}
			assertThatExceptionOfType(JarModeErrorException.class).isThrownBy(() -> run(file))
				.withMessageContaining("is not compatible; ensure jar file is valid and launch script is not enabled");
		}

		@Test
		void shouldFailIfDirectoryIsNotEmpty() throws IOException {
			File destination = file("out");
			Files.createDirectories(destination.toPath());
			Files.createFile(new File(destination, "file.txt").toPath());
			assertThatExceptionOfType(JarModeErrorException.class)
				.isThrownBy(() -> run(ExtractCommandTests.this.archive, "--destination", destination.getAbsolutePath()))
				.withMessageContaining("already exists and is not empty");
		}

		@Test
		void shouldNotFailIfDirectoryExistsButIsEmpty() throws IOException {
			File destination = file("out");
			Files.createDirectories(destination.toPath());
			run(ExtractCommandTests.this.archive, "--destination", destination.getAbsolutePath());
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("out/lib/dependency-1.jar")
				.contains("out/lib/dependency-2.jar")
				.contains("out/lib/dependency-3-SNAPSHOT.jar")
				.contains("out/test.jar");
		}

		@Test
		void shouldNotFailIfDirectoryIsNotEmptyButForceIsPassed() throws IOException {
			File destination = file("out");
			Files.createDirectories(destination.toPath());
			Files.createFile(new File(destination, "file.txt").toPath());
			run(ExtractCommandTests.this.archive, "--destination", destination.getAbsolutePath(), "--force");
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("out/lib/dependency-1.jar")
				.contains("out/lib/dependency-2.jar")
				.contains("out/lib/dependency-3-SNAPSHOT.jar")
				.contains("out/test.jar");
		}

		@Test
		void shouldExtractFilesUnderMetaInf() throws IOException {
			run(ExtractCommandTests.this.archive);
			File application = file("test/test.jar");
			List<String> entryNames = getJarEntryNames(application);
			assertThat(entryNames).contains("META-INF/build-info.properties");
		}

		@Test
		void shouldNotFailOnDuplicateDirectories() throws IOException {
			File file = createArchive(ExtractCommandTests.this.manifest, "BOOT-INF/classpath.idx",
					"/jar-contents/classpath.idx", "META-INF/native-image/", "/jar-contents/empty-file",
					"BOOT-INF/classes/META-INF/native-image/", "/jar-contents/empty-file");
			run(file);
			File application = file("test/test.jar");
			List<String> entryNames = getJarEntryNames(application);
			assertThat(entryNames).containsExactlyInAnyOrder("META-INF/", "META-INF/native-image/",
					"META-INF/MANIFEST.MF");
		}

		@Test
		void shouldFailOnDuplicateFiles() throws IOException {
			File file = createArchive(ExtractCommandTests.this.manifest, "BOOT-INF/classpath.idx",
					"/jar-contents/classpath.idx", "META-INF/native-image/native-image.properties",
					"/jar-contents/empty-file", "BOOT-INF/classes/META-INF/native-image/native-image.properties",
					"/jar-contents/empty-file");
			assertThatExceptionOfType(JarModeErrorException.class).isThrownBy(() -> run(file))
				.withMessage(
						"Duplicate jar entry 'META-INF/native-image/native-image.properties' from original location 'BOOT-INF/classes/META-INF/native-image/native-image.properties'");
		}

	}

	@Nested
	class ExtractWar {

		private Manifest manifest;

		private File war;

		@BeforeEach
		void setUp() throws IOException {
			this.manifest = createManifest("Spring-Boot-Classpath-Index: WEB-INF/classpath.idx",
					"Spring-Boot-Lib: WEB-INF/lib/", "Spring-Boot-Lib-Provided: WEB-INF/lib-provided/",
					"Spring-Boot-Classes: WEB-INF/classes/", "Start-Class: org.example.Main",
					"Spring-Boot-Layers-Index: WEB-INF/layers.idx");
			this.war = createArchive("test.war", this.manifest, null, null, null, "WEB-INF/classpath.idx",
					"/jar-contents/war-classpath.idx", "WEB-INF/layers.idx", "/jar-contents/war-layers.idx",
					"WEB-INF/lib/dependency-1.jar", "/jar-contents/dependency-1",
					"WEB-INF/lib-provided/dependency-2.jar", "/jar-contents/dependency-2",
					"org/springframework/boot/loader/launch/WarLauncher.class", "/jar-contents/JarLauncher",
					"WEB-INF/classes/application.properties", "/jar-contents/application.properties", "index.html",
					"/jar-contents/empty-file", "WEB-INF/jsp/", "/jar-contents/empty-file", "WEB-INF/jsp/hello.jsp",
					"/jar-contents/empty-file");
		}

		@Test
		void shouldCreateApplicationJar() throws IOException {
			run(this.war);
			assertThat(listFilenames())
				.contains("test/test.jar", "test/lib/dependency-1.jar", "test/lib/dependency-2.jar")
				.doesNotContain("test/test.war");
		}

		@Test
		void shouldMoveWebResourcesToMetaInfResources() throws IOException {
			run(this.war);
			assertThat(getJarEntryNames(file("test/test.jar"))).containsExactlyInAnyOrder("META-INF/MANIFEST.MF",
					"application.properties", "META-INF/", "META-INF/resources/", "META-INF/resources/index.html",
					"META-INF/resources/WEB-INF/", "META-INF/resources/WEB-INF/jsp/",
					"META-INF/resources/WEB-INF/jsp/hello.jsp");
		}

		@Test
		void shouldMoveWebResourcesToMetaInfResourcesWhenUsingLayers() throws IOException {
			run(this.war, "--layers");
			assertThat(listFilenames()).contains("test/dependencies/lib/dependency-1.jar",
					"test/dependencies/lib/dependency-2.jar");
			assertThat(getJarEntryNames(file("test/application/test.jar"))).contains("META-INF/resources/index.html",
					"META-INF/resources/WEB-INF/jsp/hello.jsp");
		}

		@Test
		void shouldFailWhenWebResourceCollidesWithClassesResource() throws IOException {
			File war = createArchive("test.war", this.manifest, null, null, null, "WEB-INF/classpath.idx",
					"/jar-contents/war-classpath.idx", "WEB-INF/lib/dependency-1.jar", "/jar-contents/dependency-1",
					"index.html", "/jar-contents/empty-file", "WEB-INF/classes/META-INF/resources/index.html",
					"/jar-contents/empty-file");
			assertThatExceptionOfType(JarModeErrorException.class).isThrownBy(() -> run(war))
				.withMessage("Duplicate jar entry 'META-INF/resources/index.html' from original location "
						+ "'WEB-INF/classes/META-INF/resources/index.html'");
		}

		@Test
		void shouldFailWhenLibraryAndProvidedLibraryHaveSameName() throws IOException {
			File war = createArchive("test.war", this.manifest, null, null, null, "WEB-INF/classpath.idx",
					"/jar-contents/war-duplicate-classpath.idx", "WEB-INF/lib/dependency-1.jar",
					"/jar-contents/dependency-1", "WEB-INF/lib-provided/dependency-1.jar",
					"/jar-contents/dependency-1");
			assertThatExceptionOfType(JarModeErrorException.class).isThrownBy(() -> run(war))
				.withMessage("Library name 'dependency-1.jar' is used by both 'WEB-INF/lib/dependency-1.jar' and "
						+ "'WEB-INF/lib-provided/dependency-1.jar'");
		}

	}

	@Nested
	class ExtractWithLayers {

		@Test
		void extractLibrariesAndCreatesApplication() throws IOException {
			run(ExtractCommandTests.this.archive, "--layers");
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("test/dependencies/lib/dependency-1.jar")
				.contains("test/dependencies/lib/dependency-2.jar")
				.contains("test/snapshot-dependencies/lib/dependency-3-SNAPSHOT.jar")
				.contains("test/application/test.jar");
		}

		@Test
		void appliesFileTimesToCreatedDirectories() {
			run(ExtractCommandTests.this.archive, "--layers");
			for (String directory : List.of("test", "test/dependencies", "test/dependencies/lib",
					"test/spring-boot-loader", "test/snapshot-dependencies", "test/snapshot-dependencies/lib",
					"test/application")) {
				assertThat(file(directory)).isDirectory().satisfies(ExtractCommandTests::fileTimeAttributes);
			}
		}

		@Test
		void extractsOnlySelectedLayers() throws IOException {
			run(ExtractCommandTests.this.archive, "--layers", "dependencies");
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("test/dependencies/lib/dependency-1.jar")
				.contains("test/dependencies/lib/dependency-2.jar")
				.doesNotContain("test/snapshot-dependencies/lib/dependency-3-SNAPSHOT.jar")
				.doesNotContain("test/application/test.jar");
		}

		@Test
		void failsIfLayersAreNotEnabled() throws IOException {
			File archive = createArchive();
			assertThatExceptionOfType(JarModeErrorException.class).isThrownBy(() -> run(archive, "--layers"))
				.withMessage("Layers are not enabled");
		}

	}

	@Nested
	class ExtractLauncher {

		@Test
		void extract() throws IOException {
			run(ExtractCommandTests.this.archive, "--launcher");
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("test/META-INF/MANIFEST.MF")
				.contains("test/BOOT-INF/classpath.idx")
				.contains("test/BOOT-INF/layers.idx")
				.contains("test/BOOT-INF/lib/dependency-1.jar")
				.contains("test/BOOT-INF/lib/dependency-2.jar")
				.contains("test/BOOT-INF/lib/dependency-3-SNAPSHOT.jar")
				.contains("test/BOOT-INF/classes/application.properties")
				.contains("test/org/springframework/boot/loader/launch/JarLauncher.class");
		}

		@Test
		void runWithJarFileThatWouldWriteEntriesOutsideDestinationFails() throws Exception {
			File file = createArchive("e/../../e.jar", "");
			assertThatIllegalStateException().isThrownBy(() -> run(file, "--launcher"))
				.withMessageContaining("Entry 'e/../../e.jar' would be written");
		}

	}

	@Nested
	class ExtractLauncherWithLayers {

		@Test
		void extract() throws IOException {
			run(ExtractCommandTests.this.archive, "--launcher", "--layers");
			List<String> filenames = listFilenames();
			assertThat(filenames).contains("test/application/META-INF/MANIFEST.MF")
				.contains("test/application/BOOT-INF/classpath.idx")
				.contains("test/application/BOOT-INF/layers.idx")
				.contains("test/dependencies/BOOT-INF/lib/dependency-1.jar")
				.contains("test/dependencies/BOOT-INF/lib/dependency-2.jar")
				.contains("test/snapshot-dependencies/BOOT-INF/lib/dependency-3-SNAPSHOT.jar")
				.contains("test/application/BOOT-INF/classes/application.properties")
				.contains("test/spring-boot-loader/org/springframework/boot/loader/launch/JarLauncher.class");
		}

		@Test
		void failsIfLayersAreNotEnabled() throws IOException {
			File archive = createArchive();
			assertThatExceptionOfType(JarModeErrorException.class)
				.isThrownBy(() -> run(archive, "--launcher", "--layers"))
				.withMessage("Layers are not enabled");
		}

		@Test
		void extractsOnlySelectedLayers() throws IOException {
			run(ExtractCommandTests.this.archive, "--launcher", "--layers", "dependencies");
			List<String> filenames = listFilenames();
			assertThat(filenames).doesNotContain("test/application/META-INF/MANIFEST.MF")
				.doesNotContain("test/application/BOOT-INF/classpath.idx")
				.doesNotContain("test/application/BOOT-INF/layers.idx")
				.contains("test/dependencies/BOOT-INF/lib/dependency-1.jar")
				.contains("test/dependencies/BOOT-INF/lib/dependency-2.jar")
				.doesNotContain("test/snapshot-dependencies/BOOT-INF/lib/dependency-3-SNAPSHOT.jar")
				.doesNotContain("test/application/BOOT-INF/classes/application.properties")
				.doesNotContain("test/spring-boot-loader/org/springframework/boot/loader/launch/JarLauncher.class");
		}

		@Test
		void extractWhenDestinationIsFileSystemRoot() throws IOException {
			Path layerDirectory = ExtractCommandTests.this.tempDir.toPath()
				.resolve("root-output")
				.resolve("dependencies")
				.toAbsolutePath()
				.normalize();
			Path outputRoot = layerDirectory.getRoot();
			String layerName = outputRoot.relativize(layerDirectory).toString().replace(File.separatorChar, '/');
			Layers layers = new Layers() {

				@Override
				public Iterator<String> iterator() {
					return List.of(layerName).iterator();
				}

				@Override
				public String getLayer(String entryName) {
					return layerName;
				}

				@Override
				public String getApplicationLayerName() {
					return layerName;
				}

			};
			runCommand((context) -> new ExtractCommand(context, layers), ExtractCommandTests.this.archive,
					"--destination", outputRoot.toString(), "--force", "--launcher", "--layers");
			assertThat(layerDirectory.resolve("BOOT-INF/lib/dependency-1.jar")).exists();
		}

	}

}
