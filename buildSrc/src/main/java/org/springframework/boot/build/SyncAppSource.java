/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build;

import javax.inject.Inject;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileSystemOperations;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;

/**
 * Tasks for syncing the source code of a Spring Boot application, filtering its
 * {@code build.gradle} to set the version of its {@code org.springframework.boot} plugin.
 *
 * @author Andy Wilkinson
 */
public abstract class SyncAppSource extends DefaultTask {

	private final FileSystemOperations fileSystemOperations;

	@Inject
	public SyncAppSource(FileSystemOperations fileSystemOperations) {
		getPluginVersion().convention(getProject().provider(() -> getProject().getVersion().toString()));
		this.fileSystemOperations = fileSystemOperations;
	}

	@InputDirectory
	public abstract DirectoryProperty getSourceDirectory();

	@OutputDirectory
	public abstract DirectoryProperty getDestinationDirectory();

	@Input
	public abstract Property<String> getPluginVersion();

	@TaskAction
	void syncAppSources() {
		this.fileSystemOperations.sync((copySpec) -> {
			copySpec.from(getSourceDirectory());
			copySpec.into(getDestinationDirectory());
			copySpec.filter((line) -> line.replace("id \"org.springframework.boot\"",
					"id \"org.springframework.boot\" version \"" + getPluginVersion().get() + "\""));
			copySpec.filter((line) -> line.replace(
					"classpath(enforcedPlatform(\"org.springframework.boot:spring-boot-dependencies\"))",
					"classpath(enforcedPlatform(\"org.springframework.boot:spring-boot-dependencies:"
							+ getPluginVersion().get() + "\"))"));
		});
	}

}
