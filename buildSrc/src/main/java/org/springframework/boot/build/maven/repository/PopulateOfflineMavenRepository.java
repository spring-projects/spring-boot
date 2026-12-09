/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.maven.repository;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.inject.Inject;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import org.gradle.api.DefaultTask;
import org.gradle.api.artifacts.ArtifactView;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.ConfigurationContainer;
import org.gradle.api.artifacts.ResolvableDependencies;
import org.gradle.api.artifacts.component.ComponentIdentifier;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.artifacts.dsl.DependencyHandler;
import org.gradle.api.artifacts.result.ResolvedArtifactResult;
import org.gradle.api.artifacts.result.ResolvedDependencyResult;
import org.gradle.api.attributes.Usage;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileCollection;
import org.gradle.api.model.ObjectFactory;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;
import org.gradle.maven.MavenModule;
import org.gradle.maven.MavenPomArtifact;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import org.springframework.util.Assert;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.FileSystemUtils;

/**
 * Task to populate an on-disk repository with all of the jars and poms of the graph of
 * dependencies declared in a {@link Configuration configuration}.
 *
 * @author Andy Wilkinson
 */
public abstract class PopulateOfflineMavenRepository extends DefaultTask {

	private final Usage mavenPublicationUsage;

	private final DependencyHandler dependencies;

	private final List<ResolvableDependencies> resolvableDependencies = new ArrayList<>();

	private final ConfigurableFileCollection mavenPublications;

	private final ConfigurationContainer configurations;

	@Inject
	public PopulateOfflineMavenRepository(DependencyHandler dependencyHandler, ObjectFactory objects,
			ConfigurationContainer configurationContainer) {
		this.dependencies = dependencyHandler;
		this.mavenPublicationUsage = objects.named(Usage.class,
				ConsumableMavenPublicationPlugin.USAGE_MAVEN_PUBLICATION);
		this.mavenPublications = objects.fileCollection();
		this.configurations = configurationContainer;
	}

	/**
	 * Registers the given dependency for isolated resolution. No dependency management is
	 * applied and the dependency is resolved separately from any others.
	 * @param dependency the dependency to include
	 */
	public void include(String dependency) {
		include(this.configurations.detachedConfiguration(this.dependencies.create(dependency)).getIncoming());
	}

	/**
	 * Registers the given resolvable dependencies for inclusion in the offline
	 * repository. Each resolvable dependencies instance is resolved in isolation.
	 * @param resolvableDependencies the resolvable dependencies to include
	 */
	public void include(ResolvableDependencies resolvableDependencies) {
		this.resolvableDependencies.add(resolvableDependencies);
		ArtifactView artifactView = resolvableDependencies.artifactView((view) -> view
			.attributes((attributes) -> attributes.attribute(Usage.USAGE_ATTRIBUTE, this.mavenPublicationUsage))
			.withVariantReselection());
		this.mavenPublications.from(artifactView.getFiles());
	}

	@InputFiles
	FileCollection getContents() {
		return this.mavenPublications;
	}

	@OutputDirectory
	public abstract DirectoryProperty getOutputDirectory();

	@TaskAction
	void populateOfflineMavenRepository() {
		FileSystemUtils.deleteRecursively(getOutputDirectory().getAsFile().get());
		for (ResolvableDependencies source : this.resolvableDependencies) {
			for (ResolvedArtifactResult result : source.getArtifacts()) {
				ComponentIdentifier identifier = result.getId().getComponentIdentifier();
				if (identifier instanceof ModuleComponentIdentifier) {
					writeToOfflineRepository(result, (ModuleComponentIdentifier) identifier);
				}
			}
			getProject().getDependencies()
				.createArtifactResolutionQuery()
				.forComponents(componentsOf(source))
				.withArtifacts(MavenModule.class, Collections.singletonList(MavenPomArtifact.class))
				.execute()
				.getResolvedComponents()
				.stream()
				.flatMap((result) -> result.getArtifacts(MavenPomArtifact.class).stream())
				.filter(ResolvedArtifactResult.class::isInstance)
				.map(ResolvedArtifactResult.class::cast)
				.flatMap(this::poms)
				.forEach((result) -> writeToOfflineRepository(result,
						(ModuleComponentIdentifier) result.getId().getComponentIdentifier()));
		}
		this.mavenPublications.forEach((mavenPublication) -> {
			Path root = mavenPublication.toPath();
			Path destination = getOutputDirectory().getAsFile().get().toPath();
			try {
				Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
					@Override
					public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
						Files.createDirectories(destination.resolve(root.relativize(dir)));
						return FileVisitResult.CONTINUE;
					}

					@Override
					public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
						if (!file.getFileName().toString().startsWith("maven-metadata.xml")) {
							Path output = destination.resolve(root.relativize(file));
							output = output.resolveSibling(normalizeSnapshotVersion(output.getFileName()
								.toString()
								.replaceAll("-[0-9]{8}\\.[0-9]{6}+-[0-9]+", "-SNAPSHOT")));
							Files.copy(file, output, StandardCopyOption.REPLACE_EXISTING);
						}
						return FileVisitResult.CONTINUE;
					}
				});
			}
			catch (IOException ex) {
				throw new UncheckedIOException(ex);
			}
		});
	}

	private void writeToOfflineRepository(ResolvedArtifactResult result, ModuleComponentIdentifier identifier) {
		String path = identifier.getGroup().replace('.', '/') + "/" + identifier.getModule() + "/"
				+ identifier.getVersion() + "/"
				+ result.getFile()
					.getName()
					.replace(identifier.getVersion() + "-" + identifier.getVersion(), identifier.getVersion());
		path = normalizeSnapshotVersion(path);
		File file = getOutputDirectory().file(path).get().getAsFile();
		file.getParentFile().mkdirs();
		try {
			if (file.getName().endsWith(".pom")) {
				String content = FileCopyUtils.copyToString(new FileReader(result.getFile())).replace("&oslash;", "o");
				FileCopyUtils.copy(content, new FileWriter(file));
			}
			else {
				FileCopyUtils.copy(result.getFile(), file);
			}
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

	private String normalizeSnapshotVersion(String input) {
		return input.replaceAll("-[0-9]{8}\\.[0-9]{6}+-[0-9]+", "-SNAPSHOT");
	}

	private Stream<ResolvedArtifactResult> poms(ResolvedArtifactResult pomArtifact) {
		List<ResolvedArtifactResult> poms = new ArrayList<>();
		ResolvedArtifactResult candidate = pomArtifact;
		Map<String, String> properties = new HashMap<>();
		List<PomReference> imports = new ArrayList<>();
		while (candidate != null) {
			poms.add(candidate);
			Pom pom = Pom.of(candidate.getFile());
			properties.putAll(pom.properties);
			imports.addAll(pom.imported);
			candidate = parentPom(pom);
		}
		properties.put("${project.version}",
				((ModuleComponentIdentifier) pomArtifact.getId().getComponentIdentifier()).getVersion());
		for (PomReference imported : imports) {
			ResolvedArtifactResult resolved = resolve(imported, properties);
			while (resolved != null) {
				poms.add(resolved);
				Pom pom = Pom.of(resolved.getFile());
				resolved = parentPom(pom);
			}
		}
		return poms.stream();
	}

	private List<ComponentIdentifier> componentsOf(ResolvableDependencies resolvableDependencies) {
		return resolvableDependencies.getResolutionResult()
			.getAllDependencies()
			.stream()
			.filter(ResolvedDependencyResult.class::isInstance)
			.map(ResolvedDependencyResult.class::cast)
			.map((resolved) -> resolved.getSelected().getId())
			.distinct()
			.collect(Collectors.toList());
	}

	private ResolvedArtifactResult parentPom(Pom pom) {
		PomReference parentPom = pom.parent;
		return (parentPom != null) ? resolve(parentPom, Collections.emptyMap()) : null;
	}

	private ResolvedArtifactResult resolve(PomReference reference, Map<String, String> properties) {
		String version = resolveProperty(reference.version, properties);
		List<ResolvedArtifactResult> results = this.dependencies.createArtifactResolutionQuery()
			.forModule(reference.groupId, reference.artifactId, version)
			.withArtifacts(MavenModule.class, Collections.singletonList(MavenPomArtifact.class))
			.execute()
			.getResolvedComponents()
			.stream()
			.flatMap((resolved) -> resolved.getArtifacts(MavenPomArtifact.class).stream())
			.filter(ResolvedArtifactResult.class::isInstance)
			.map(ResolvedArtifactResult.class::cast)
			.collect(Collectors.toList());
		Assert.state(results.size() == 1, () -> "Expected one result for resolution of " + reference.groupId + ":"
				+ reference.artifactId + ":" + version + " but got " + results.size());
		return results.get(0);
	}

	private String resolveProperty(String name, Map<String, String> properties) {
		String value = name;
		while (value.startsWith("${")) {
			value = properties.get(value);
		}
		return value;
	}

	private static final class Pom {

		private static final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();

		private final PomReference parent;

		private final List<PomReference> imported;

		private final Map<String, String> properties;

		private Pom(PomReference parent, Map<String, String> properties, List<PomReference> imported) {
			this.parent = parent;
			this.properties = properties;
			this.imported = imported;
		}

		private static Pom of(File pomFile) {
			try {
				String content = FileCopyUtils.copyToString(new FileReader(pomFile)).replace("&oslash;", "o");
				Document pom = documentBuilderFactory.newDocumentBuilder()
					.parse(new InputSource(new StringReader(content)));
				XPathFactory xpathFactory = XPathFactory.newInstance();
				XPath xpath = xpathFactory.newXPath();
				Node parentNode = (Node) xpath.evaluate("/project/parent", pom, XPathConstants.NODE);
				PomReference parent = (parentNode != null)
						? new PomReference((String) xpath.evaluate("groupId/text()", parentNode, XPathConstants.STRING),
								(String) xpath.evaluate("artifactId/text()", parentNode, XPathConstants.STRING),
								(String) xpath.evaluate("version/text()", parentNode, XPathConstants.STRING))
						: null;
				NodeList propertyNodes = (NodeList) xpath.evaluate("/project/properties/*", pom,
						XPathConstants.NODESET);
				Map<String, String> properties = new HashMap<>();
				for (int i = 0; i < propertyNodes.getLength(); i++) {
					Node propertyNode = propertyNodes.item(i);
					properties.put("${" + propertyNode.getNodeName() + "}", propertyNode.getTextContent());
				}
				NodeList importNodes = (NodeList) xpath.evaluate(
						"/project/dependencyManagement/dependencies/dependency[scope/text()=\"import\"]", pom,
						XPathConstants.NODESET);
				List<PomReference> imported = new ArrayList<>();
				for (int i = 0; i < importNodes.getLength(); i++) {
					Node importNode = importNodes.item(i);
					imported.add(new PomReference(
							(String) xpath.evaluate("groupId/text()", importNode, XPathConstants.STRING),
							(String) xpath.evaluate("artifactId/text()", importNode, XPathConstants.STRING),
							(String) xpath.evaluate("version/text()", importNode, XPathConstants.STRING)));
				}
				return new Pom(parent, properties, imported);
			}
			catch (Exception ex) {
				throw new RuntimeException(ex);
			}
		}

	}

	private static final class PomReference {

		private final String groupId;

		private final String artifactId;

		private final String version;

		private PomReference(String groupId, String artifactId, String version) {
			this.groupId = groupId;
			this.artifactId = artifactId;
			this.version = version;
		}

		@Override
		public String toString() {
			return this.groupId + ":" + this.artifactId + ":" + this.version;
		}

	}

}
