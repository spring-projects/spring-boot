/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.maven;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.gradle.api.GradleException;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.file.Directory;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.JavaExec;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskExecutionException;
import org.gradle.process.internal.ExecException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.util.FileCopyUtils;

/**
 * A custom {@link JavaExec} {@link Task task} for running Maven.
 *
 * @author Andy Wilkinson
 */
public abstract class MavenExec extends JavaExec {

	private final Logger logger = LoggerFactory.getLogger(MavenExec.class);

	private final File offlineMavenRepository;

	private final File localM2Repository;

	private File projectDir;

	public MavenExec() {
		setClasspath(mavenConfiguration(getProject()));
		args("--batch-mode");
		getMainClass().set("org.apache.maven.cli.MavenCli");
		getPom().set(getProjectDir().file("pom.xml"));
		Directory buildDirectory = getProject().getLayout().getBuildDirectory().get();
		this.offlineMavenRepository = buildDirectory.dir("offline-maven-repository").getAsFile();
		this.localM2Repository = buildDirectory.dir("local-m2-repository").getAsFile();
	}

	private Configuration mavenConfiguration(Project project) {
		Configuration existing = project.getConfigurations().findByName("maven");
		if (existing != null) {
			return existing;
		}
		return project.getConfigurations().create("maven", (maven) -> {
			maven.getDependencies().add(project.getDependencies().create("org.apache.maven:maven-embedder:3.6.3"));
			maven.getDependencies().add(project.getDependencies().create("org.apache.maven:maven-compat:3.6.3"));
			maven.getDependencies().add(project.getDependencies().create("org.slf4j:slf4j-simple:1.7.5"));
			maven.getDependencies()
				.add(project.getDependencies()
					.create("org.apache.maven.resolver:maven-resolver-connector-basic:1.4.1"));
			maven.getDependencies()
				.add(project.getDependencies().create("org.apache.maven.resolver:maven-resolver-transport-file:1.4.1"));
			maven.getDependencies()
				.add(project.getDependencies().create("org.apache.maven.resolver:maven-resolver-transport-http:1.4.1"));
		});
	}

	@Internal
	public abstract DirectoryProperty getProjectDir();

	@InputFile
	@PathSensitive(PathSensitivity.RELATIVE)
	abstract RegularFileProperty getPom();

	@Override
	public void exec() {
		File workingDir = getProjectDir().getAsFile().get();
		workingDir(workingDir);
		systemProperty("maven.multiModuleProjectDirectory", workingDir.getAbsolutePath());
		try {
			File settingsXml = new File(getTemporaryDir(), "settings.xml");
			prepareSettingsXml(settingsXml);
			args("--settings", settingsXml);
			Path logFile = Files.createTempFile(getName(), ".log");
			try {
				args("--log-file", logFile.toFile().getAbsolutePath());
				super.exec();
				if (this.logger.isInfoEnabled()) {
					Files.readAllLines(logFile).forEach(this.logger::info);
				}
			}
			catch (ExecException ex) {
				System.out.println("Exec exception! Dumping log");
				Files.readAllLines(logFile).forEach(System.out::println);
				throw ex;
			}
		}
		catch (IOException ex) {
			throw new TaskExecutionException(this, ex);
		}
	}

	private void prepareSettingsXml(File settingsXml) {
		try {
			String settingsXmlContent = FileCopyUtils
				.copyToString(new InputStreamReader(getClass().getResourceAsStream("maven-exec-settings.xml"),
						StandardCharsets.UTF_8))
				.replace("@offlineMavenRepositoryUrl@", this.offlineMavenRepository.toURI().toURL().toString())
				.replace("@localRepositoryPath@", this.localM2Repository.getAbsolutePath())
				.replace("@mavenCentralMirror@", getMavenCentralMirrorConfiguration());
			FileCopyUtils.copy(settingsXmlContent, new FileWriter(settingsXml));
		}
		catch (IOException ex) {
			throw new GradleException("Failed to prepare settings.xml", ex);
		}
	}

	private String getMavenCentralMirrorConfiguration() {
		String mirrorUrl = System.getenv("MAVEN_CENTRAL_MIRROR_URL");
		if (mirrorUrl == null) {
			return "";
		}
		StringWriter mirrorConfiguration = new StringWriter();
		PrintWriter writer = new PrintWriter(mirrorConfiguration);
		writer.println("<mirrors>");
		writer.println("	<mirror>");
		writer.println("		<id>maven-central-mirror</id>");
		writer.println("		<mirrorOf>central</mirrorOf>");
		writer.println("		<url>${env.MAVEN_CENTRAL_MIRROR_URL}</url>");
		writer.println("	</mirror>");
		writer.println("</mirrors>");
		writer.println("<servers>");
		writer.println("	<server>");
		writer.println("		<id>maven-central-mirror</id>");
		writer.println("		<username>${env.MAVEN_CENTRAL_MIRROR_USERNAME}</username>");
		writer.println("		<password>${env.MAVEN_CENTRAL_MIRROR_PASSWORD}</password>");
		writer.println("	</server>");
		writer.println("</servers>");
		return mirrorConfiguration.toString();
	}

}
