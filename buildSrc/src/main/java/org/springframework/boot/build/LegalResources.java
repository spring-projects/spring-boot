/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.gradle.api.DefaultTask;
import org.gradle.api.Task;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;

import org.springframework.boot.build.properties.BuildType;

/**
 * {@link Task} to provide legal {@code LICENSE} and {@code NOTICE} resources.
 *
 * @author Phillip Webb
 */
public abstract class LegalResources extends DefaultTask {

	@Input
	public abstract Property<BuildType> getBuildType();

	@OutputDirectory
	public abstract DirectoryProperty getDestinationDirectory();

	@TaskAction
	void extractResources() throws IOException {
		Path destination = getDestinationDirectory().get().getAsFile().toPath();
		Path root = getProject().getRootDir().toPath();
		String notice = readString(root.resolve("NOTICE"));
		String license = readString(root.resolve("LICENSE"));
		if (getBuildType().get() == BuildType.COMMERCIAL) {
			Path commercialAssets = root.resolve(".build").resolve("commercial");
			license = readString(commercialAssets.resolve("foundation-agreement"));
			String noticePreamble = Files.readString(commercialAssets.resolve("notice-preamble"),
					StandardCharsets.UTF_8);
			notice = notice.replaceFirst("(?s)^.*\\(https://spring.io/\\)\\.\n", noticePreamble);
		}
		Files.writeString(destination.resolve("LICENSE"), license, StandardCharsets.UTF_8);
		Files.writeString(destination.resolve("NOTICE"), notice, StandardCharsets.UTF_8);
	}

	private String readString(Path path) throws IOException {
		return Files.readString(path, StandardCharsets.UTF_8).replaceAll("\r\n", "\n");
	}

}
