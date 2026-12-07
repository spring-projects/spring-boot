/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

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
		StandardCopyOption[] copyOptions = { StandardCopyOption.REPLACE_EXISTING };
		switch (getBuildType().get()) {
			case OPEN_SOURCE -> {
				Files.copy(root.resolve("LICENSE"), destination.resolve("LICENSE"), copyOptions);
				Files.copy(root.resolve("NOTICE"), destination.resolve("NOTICE"), copyOptions);
			}
			case COMMERCIAL -> {
				Path commercialAssets = root.resolve(".build").resolve("commercial");
				Files.copy(commercialAssets.resolve("foundation-agreement"), destination.resolve("LICENSE"),
						copyOptions);
				String notice = Files.readString(root.resolve("NOTICE"), StandardCharsets.UTF_8);
				String noticePreamble = Files.readString(commercialAssets.resolve("notice-preamble"),
						StandardCharsets.UTF_8);
				notice = notice.replaceFirst("(?s)^.*\\(https://spring.io/\\)\\.\n", noticePreamble);
				Files.writeString(destination.resolve("NOTICE"), notice, StandardCharsets.UTF_8);
			}
		}
	}

}
