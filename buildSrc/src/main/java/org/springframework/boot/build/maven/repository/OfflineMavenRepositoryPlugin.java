/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.maven.repository;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;

/**
 * Plugin that creates an on-disk Maven repository that is suitable for offline use. The
 * repository is populated with all of the jars and poms of the graph of dependencies
 * declared in the {@code offlineMavenRepository} configuration. Individual dependency
 * graph roots can also be {@link PopulateOfflineMavenRepository#include(String)
 * registered}.
 *
 * @author Andy Wilkinson
 */
public class OfflineMavenRepositoryPlugin implements Plugin<Project> {

	/**
	 * Name of the {@link PopulateOfflineMavenRepository} task that populates the offline
	 * repository.
	 */
	public static final String POPULATE_OFFLINE_MAVEN_REPOSITORY_TASK_NAME = "populateOfflineMavenRepository";

	@Override
	public void apply(Project target) {
		Configuration mavenRepositoryConfiguration = target.getConfigurations()
			.create("offlineMavenRepository", (configuration) -> {
				configuration.setCanBeResolved(true);
				configuration.setCanBeConsumed(false);
			});
		target.getTasks()
			.register(POPULATE_OFFLINE_MAVEN_REPOSITORY_TASK_NAME, PopulateOfflineMavenRepository.class,
					target.getDependencies())
			.configure((task) -> {
				task.include(mavenRepositoryConfiguration.getIncoming());
				task.getOutputDirectory()
					.convention(target.getLayout().getBuildDirectory().dir("offline-maven-repository"));
			});
	}

}
