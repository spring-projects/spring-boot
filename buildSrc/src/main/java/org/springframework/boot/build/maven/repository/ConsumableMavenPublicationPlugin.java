/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.maven.repository;

import java.io.File;

import org.gradle.api.Action;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.Task;
import org.gradle.api.artifacts.Configuration;
import org.gradle.api.artifacts.Dependency;
import org.gradle.api.artifacts.DependencySet;
import org.gradle.api.artifacts.ModuleDependency;
import org.gradle.api.artifacts.ProjectDependency;
import org.gradle.api.attributes.Category;
import org.gradle.api.attributes.Usage;
import org.gradle.api.plugins.JavaLibraryPlugin;
import org.gradle.api.plugins.JavaPlatformPlugin;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.publish.PublishingExtension;
import org.gradle.api.publish.maven.MavenPublication;
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin;

import org.springframework.util.FileSystemUtils;

/**
 * A plugin to make a project's Maven publication available for consumption. The
 * publication can be consumed through variant selection and a {@link Usage} attribute
 * with the value {@link #USAGE_MAVEN_PUBLICATION}.
 *
 * @author Andy Wilkinson
 */
public class ConsumableMavenPublicationPlugin implements Plugin<Project> {

	/**
	 * {@link MavenPublication} of a component.
	 */
	public static final String USAGE_MAVEN_PUBLICATION = "maven-publication";

	/**
	 * Name of the {@code consumableMavenPublication} configuration.
	 */
	public static final String CONSUMABLE_MAVEN_PUBLICATION_CONFIGURATION_NAME = "consumableMavenPublication";

	/**
	 * Name of the task that publishes to the project repository.
	 */
	public static final String PUBLISH_TO_PROJECT_REPOSITORY_TASK_NAME = "publishMavenPublicationToProjectRepository";

	@Override
	public void apply(Project project) {
		project.getPlugins().apply(MavenPublishPlugin.class);
		PublishingExtension publishing = project.getExtensions().getByType(PublishingExtension.class);
		File repositoryLocation = project.getLayout().getBuildDirectory().dir("maven-repository").get().getAsFile();
		publishing.getRepositories().maven((mavenRepository) -> {
			mavenRepository.setName("project");
			mavenRepository.setUrl(repositoryLocation.toURI());
		});
		Configuration consumableMavenPublication = project.getConfigurations()
			.create(CONSUMABLE_MAVEN_PUBLICATION_CONFIGURATION_NAME);
		consumableMavenPublication.attributes((attributes) -> attributes.attribute(Usage.USAGE_ATTRIBUTE,
				project.getObjects().named(Usage.class, ConsumableMavenPublicationPlugin.USAGE_MAVEN_PUBLICATION)));
		project.getTasks()
			.matching((task) -> task.getName().equals(PUBLISH_TO_PROJECT_REPOSITORY_TASK_NAME))
			.all((task) -> setUpProjectRepository(consumableMavenPublication, project, task, repositoryLocation));
		project.getTasks()
			.matching((task) -> task.getName().equals("publishPluginMavenPublicationToProjectRepository"))
			.all((task) -> setUpProjectRepository(consumableMavenPublication, project, task, repositoryLocation));
	}

	private void setUpProjectRepository(Configuration consumableMavenPublication, Project project, Task publishTask,
			File repositoryLocation) {
		publishTask.doFirst(new CleanAction(repositoryLocation));
		project.getArtifacts()
			.add(consumableMavenPublication.getName(), repositoryLocation, (artifact) -> artifact.builtBy(publishTask));
		DependencySet target = consumableMavenPublication.getDependencies();
		project.getPlugins()
			.withType(JavaPlugin.class)
			.all((javaPlugin) -> addMavenRepositoryProjectDependencies(project,
					JavaPlugin.IMPLEMENTATION_CONFIGURATION_NAME, target));
		project.getPlugins()
			.withType(JavaLibraryPlugin.class)
			.all((javaLibraryPlugin) -> addMavenRepositoryProjectDependencies(project,
					JavaPlugin.API_CONFIGURATION_NAME, target));
		project.getPlugins().withType(JavaPlatformPlugin.class).all((javaPlugin) -> {
			addMavenRepositoryProjectDependencies(project, JavaPlatformPlugin.API_CONFIGURATION_NAME, target);
			addMavenRepositoryPlatformDependencies(project, JavaPlatformPlugin.API_CONFIGURATION_NAME, target);
		});
	}

	private void addMavenRepositoryProjectDependencies(Project project, String sourceConfigurationName,
			DependencySet target) {
		project.getConfigurations()
			.getByName(sourceConfigurationName)
			.getDependencies()
			.withType(ProjectDependency.class)
			.all((dependency) -> {
				ProjectDependency copy = dependency.copy();
				if (copy.getAttributes().isEmpty()) {
					copy.setTargetConfiguration(CONSUMABLE_MAVEN_PUBLICATION_CONFIGURATION_NAME);
				}
				target.add(copy);
			});
	}

	private void addMavenRepositoryPlatformDependencies(Project project, String sourceConfigurationName,
			DependencySet target) {
		project.getConfigurations()
			.getByName(sourceConfigurationName)
			.getDependencies()
			.withType(ModuleDependency.class)
			.matching((dependency) -> {
				Category category = dependency.getAttributes().getAttribute(Category.CATEGORY_ATTRIBUTE);
				return Category.REGULAR_PLATFORM.equals(category.getName());
			})
			.all((dependency) -> {
				Dependency pom = project.getDependencies()
					.create(dependency.getGroup() + ":" + dependency.getName() + ":" + dependency.getVersion());
				target.add(pom);
			});
	}

	private static final class CleanAction implements Action<Task> {

		private final File location;

		private CleanAction(File location) {
			this.location = location;
		}

		@Override
		public void execute(Task task) {
			FileSystemUtils.deleteRecursively(this.location);
		}

	}

}
