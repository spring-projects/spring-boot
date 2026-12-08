/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;

import javax.inject.Inject;

import org.gradle.api.Task;
import org.gradle.api.artifacts.repositories.MavenArtifactRepository;
import org.gradle.api.tasks.TaskAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.build.bom.BomExtension;
import org.springframework.boot.build.bom.Library;
import org.springframework.boot.build.bom.bomr.ReleaseSchedule.Release;
import org.springframework.boot.build.bom.bomr.github.Milestone;
import org.springframework.boot.build.bom.bomr.version.DependencyVersion;
import org.springframework.boot.build.properties.BuildProperties;
import org.springframework.boot.build.properties.BuildType;
import org.springframework.util.Assert;

/**
 * A {@link Task} to move to snapshot dependencies.
 *
 * @author Andy Wilkinson
 */
public abstract class MoveToSnapshots extends UpgradeDependencies {

	private static final Logger logger = LoggerFactory.getLogger(MoveToSnapshots.class);

	private final BuildType buildType = BuildProperties.get(getProject()).buildType();

	@Inject
	public MoveToSnapshots(BomExtension bom) {
		super(bom, true);
		getProject().getRepositories().withType(MavenArtifactRepository.class, (repository) -> {
			String name = repository.getName();
			if (name.startsWith("spring-") && name.endsWith("-snapshot")) {
				getRepositoryNames().add(name);
			}
		});
	}

	@Override
	@TaskAction
	void upgradeDependencies() {
		super.upgradeDependencies();
	}

	@Override
	protected String commitMessage(Upgrade upgrade, Integer issueNumber) {
		String message = "Start building against " + upgrade.toRelease().getNameAndVersion() + " snapshots";
		if (issueNumber != null) {
			message += "\n\nSee gh-" + issueNumber;
		}
		return message;
	}

	@Override
	protected boolean eligible(Library library) {
		return library.isFirstParty() && super.eligible(library);
	}

	@Override
	protected BiFunction<Library, DependencyVersion, VersionOption> createVersionOptionResolver(Milestone milestone) {
		BiFunction<Library, DependencyVersion, VersionOption> resolver = super.createVersionOptionResolver(milestone);
		ReleaseTrain releaseTrain = loadReleaseTrain();
		if (releaseTrain != null) {
			return createVersionOptionResolver(resolver, releaseTrain::getVersions,
					"in release train " + releaseTrain.getName());
		}
		OffsetDateTime dueOn = milestone.getDueOn();
		Assert.state(dueOn != null, () -> "No release date available. Schedule the %s milestone or use --release-train"
			.formatted(milestone.getName()));
		return createVersionOptionResolver(resolver, scheduledReleases(getScheduledReleases(dueOn)),
				"scheduled before " + dueOn);
	}

	/**
	 * Create a version option resolver that only accepts snapshots of an upcoming
	 * release, offering a {@link VersionOption.SnapshotVersionOption} so that the
	 * resulting {@link Upgrade} refers to that release.
	 * @param resolver the resolver to delegate to
	 * @param upcomingReleases the upcoming release versions of a library
	 * @param upcomingReleasesDescription a description of the upcoming releases (for
	 * logging purposes)
	 * @return the version option resolver
	 */
	static BiFunction<Library, DependencyVersion, VersionOption> createVersionOptionResolver(
			BiFunction<Library, DependencyVersion, VersionOption> resolver,
			Function<Library, Collection<DependencyVersion>> upcomingReleases, String upcomingReleasesDescription) {
		return (library, dependencyVersion) -> {
			VersionOption versionOption = resolver.apply(library, dependencyVersion);
			if (versionOption != null) {
				Optional<DependencyVersion> match = upcomingReleases.apply(library)
					.stream()
					.filter(dependencyVersion::isSnapshotFor)
					.findFirst();
				if (match.isPresent()) {
					return new VersionOption.SnapshotVersionOption(versionOption.getVersion(), match.get());
				}
				if (logger.isInfoEnabled()) {
					logger.info("Ignoring {}. No release of {} {}", dependencyVersion, library.getName(),
							upcomingReleasesDescription);
				}
			}
			return null;
		};
	}

	/**
	 * Return a function that provides the upcoming release versions of a library based on
	 * the specified scheduled releases.
	 * @param scheduledReleases the scheduled releases, keyed by calendar name
	 * @return the upcoming releases function
	 */
	static Function<Library, Collection<DependencyVersion>> scheduledReleases(
			Map<String, List<Release>> scheduledReleases) {
		return (library) -> scheduledReleases.getOrDefault(library.getCalendarName(), Collections.emptyList())
			.stream()
			.map(Release::getVersion)
			.toList();
	}

	private Map<String, List<Release>> getScheduledReleases(OffsetDateTime releaseDate) {
		ReleaseSchedule releaseSchedule = new ReleaseSchedule(this.buildType);
		return releaseSchedule.releasesBetween(OffsetDateTime.now(), releaseDate);
	}

}
