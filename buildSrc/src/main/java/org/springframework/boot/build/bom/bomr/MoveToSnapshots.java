/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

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
		OffsetDateTime releaseDate = (milestone.getDueOn() != null) ? milestone.getDueOn() : releaseTrainDate();
		Assert.state(releaseDate != null,
				() -> "No release date available. Schedule the %s milestone or use --release-train to provide a release date"
					.formatted(milestone.getName()));
		Map<String, List<Release>> scheduledReleases = getScheduledReleases(releaseDate);
		return createVersionOptionResolver(super.createVersionOptionResolver(milestone), scheduledReleases,
				releaseDate);
	}

	/**
	 * Create a version option resolver that only accepts snapshots of a release that is
	 * scheduled, offering a {@link VersionOption.SnapshotVersionOption} so that the
	 * resulting {@link Upgrade} refers to the scheduled release.
	 * @param resolver the resolver to delegate to
	 * @param scheduledReleases the scheduled releases, keyed by calendar name
	 * @param releaseDate the release date (for logging purposes)
	 * @return the version option resolver
	 */
	static BiFunction<Library, DependencyVersion, VersionOption> createVersionOptionResolver(
			BiFunction<Library, DependencyVersion, VersionOption> resolver,
			Map<String, List<Release>> scheduledReleases, OffsetDateTime releaseDate) {
		return (library, dependencyVersion) -> {
			VersionOption versionOption = resolver.apply(library, dependencyVersion);
			if (versionOption != null) {
				List<Release> releases = scheduledReleases.get(library.getCalendarName());
				if (releases != null) {
					List<Release> matches = releases.stream()
						.filter((release) -> dependencyVersion.isSnapshotFor(release.getVersion()))
						.toList();
					if (!matches.isEmpty()) {
						return new VersionOption.SnapshotVersionOption(versionOption.getVersion(),
								matches.get(0).getVersion());
					}
				}
				if (logger.isInfoEnabled()) {
					logger.info("Ignoring {}. No release of {} scheduled before {}", dependencyVersion,
							library.getName(), releaseDate);
				}
			}
			return null;
		};
	}

	private OffsetDateTime releaseTrainDate() {
		return getReleaseTrain()
			.map((releaseTrain) -> LocalDate.parse(releaseTrain, DateTimeFormatter.ofPattern("yyyy.MM.dd")))
			.map((date) -> OffsetDateTime.of(date, LocalTime.of(23, 59, 59), ZoneOffset.UTC))
			.getOrNull();
	}

	private Map<String, List<Release>> getScheduledReleases(OffsetDateTime releaseDate) {
		ReleaseSchedule releaseSchedule = new ReleaseSchedule(this.buildType);
		return releaseSchedule.releasesBetween(OffsetDateTime.now(), releaseDate);
	}

}
