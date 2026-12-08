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
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import org.springframework.boot.build.bom.Library;
import org.springframework.boot.build.bom.bomr.ReleaseSchedule.Release;
import org.springframework.boot.build.bom.bomr.version.DependencyVersion;
import org.springframework.boot.build.properties.BuildType;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Tests for {@link MoveToSnapshots}.
 *
 * @author Stephane Nicoll
 */
class MoveToSnapshotsTests {

	private static final OffsetDateTime START = OffsetDateTime.parse("2026-02-03T00:00Z");

	private static final OffsetDateTime END = OffsetDateTime.parse("2026-02-19T23:59Z");

	private static final BiFunction<Library, DependencyVersion, VersionOption> ACCEPT_ALL = (library,
			version) -> new VersionOption.ResolvedVersionOption(version, Collections.emptyList());

	private static final Function<Library, Collection<DependencyVersion>> RELEASE_TRAIN = (
			library) -> Stream.of("7.0.12", "7.0.12.1", "7.1.1", "7.1.1.1").map(DependencyVersion::parse).toList();

	@Test
	void commercialSnapshotOfScheduledEnterpriseReleaseUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(BuildType.COMMERCIAL, "Spring Framework", "6.1.24", "6.1.25-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.from().getNameAndVersion()).isEqualTo("Spring Framework 6.1.24");
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 6.1.25-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 6.1.25");
	}

	@Test
	void commercialSnapshotOfScheduledEnterpriseHotfixReleaseUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(BuildType.COMMERCIAL, "Spring Framework", "7.0.3", "7.0.3.1-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.from().getNameAndVersion()).isEqualTo("Spring Framework 7.0.3");
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 7.0.3.1-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 7.0.3.1");
	}

	@Test
	void commercialSnapshotOfUnscheduledEnterpriseHotfixReleaseIsIgnored() {
		assertThat(resolveUpgrade(BuildType.COMMERCIAL, "Spring Framework", "7.0.4", "7.0.4.1-SNAPSHOT")).isNull();
	}

	@Test
	void commercialSnapshotOfScheduledOpenSourceReleaseUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(BuildType.COMMERCIAL, "Spring Framework", "6.2.15", "6.2.16-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 6.2.16-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 6.2.16");
	}

	@Test
	void commercialSnapshotOfScheduledOpenSourceReleaseWithScheduledHotfixUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(BuildType.COMMERCIAL, "Spring Framework", "7.0.3.1", "7.0.4-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 7.0.4-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 7.0.4");
	}

	@Test
	void commercialSnapshotOfUnscheduledReleaseIsIgnored() {
		assertThat(resolveUpgrade(BuildType.COMMERCIAL, "Spring Framework", "6.2.15", "6.2.17-SNAPSHOT")).isNull();
	}

	@Test
	void openSourceSnapshotOfScheduledReleaseUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(BuildType.OPEN_SOURCE, "Spring Framework", "6.2.15", "6.2.16-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 6.2.16-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 6.2.16");
	}

	@Test
	void openSourceSnapshotOfScheduledEnterpriseReleaseIsIgnored() {
		assertThat(resolveUpgrade(BuildType.OPEN_SOURCE, "Spring Framework", "6.1.24", "6.1.25-SNAPSHOT")).isNull();
	}

	@Test
	void openSourceSnapshotOfScheduledEnterpriseHotfixReleaseIsIgnored() {
		assertThat(resolveUpgrade(BuildType.OPEN_SOURCE, "Spring Framework", "7.0.3", "7.0.3.1-SNAPSHOT")).isNull();
	}

	@Test
	void versionRejectedByDelegateIsIgnored() {
		Library library = library("Spring Framework", "6.1.24");
		BiFunction<Library, DependencyVersion, VersionOption> resolver = MoveToSnapshots.createVersionOptionResolver(
				(candidate, version) -> null,
				MoveToSnapshots.scheduledReleases(scheduledReleases(BuildType.COMMERCIAL)), "test");
		assertThat(resolver.apply(library, DependencyVersion.parse("6.1.25-SNAPSHOT"))).isNull();
	}

	@Test
	void snapshotOfReleaseInReleaseTrainUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(RELEASE_TRAIN, "Spring Framework", "7.0.11", "7.0.12-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 7.0.12-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 7.0.12");
	}

	@Test
	void snapshotOfHotfixReleaseInReleaseTrainUpgradesToRelease() {
		Upgrade upgrade = resolveUpgrade(RELEASE_TRAIN, "Spring Framework", "7.0.12", "7.0.12.1-SNAPSHOT");
		assertThat(upgrade).isNotNull();
		assertThat(upgrade.to().getNameAndVersion()).isEqualTo("Spring Framework 7.0.12.1-SNAPSHOT");
		assertThat(upgrade.toRelease().getNameAndVersion()).isEqualTo("Spring Framework 7.0.12.1");
	}

	@Test
	void snapshotOfReleaseNotInReleaseTrainIsIgnored() {
		assertThat(resolveUpgrade(RELEASE_TRAIN, "Spring Framework", "7.0.12", "7.0.13-SNAPSHOT")).isNull();
	}

	@Test
	void snapshotOfHotfixReleaseNotInReleaseTrainIsIgnored() {
		assertThat(resolveUpgrade(RELEASE_TRAIN, "Spring Framework", "7.0.12", "7.0.12.2-SNAPSHOT")).isNull();
	}

	private Upgrade resolveUpgrade(BuildType buildType, String name, String version, String candidate) {
		return resolveUpgrade(MoveToSnapshots.scheduledReleases(scheduledReleases(buildType)), name, version,
				candidate);
	}

	private Upgrade resolveUpgrade(Function<Library, Collection<DependencyVersion>> upcomingReleases, String name,
			String version, String candidate) {
		Library library = library(name, version);
		BiFunction<Library, DependencyVersion, VersionOption> resolver = MoveToSnapshots
			.createVersionOptionResolver(ACCEPT_ALL, upcomingReleases, "test");
		VersionOption versionOption = resolver.apply(library, DependencyVersion.parse(candidate));
		if (versionOption == null) {
			return null;
		}
		assertThat(versionOption).isInstanceOf(VersionOption.SnapshotVersionOption.class);
		return versionOption.upgrade(library);
	}

	private Map<String, List<Release>> scheduledReleases(BuildType buildType) {
		RestClient.Builder restBuilder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(restBuilder).build();
		server.expect(requestTo("https://calendar.spring.io/releases?start=" + START + "&end=" + END))
			.andRespond(withSuccess(new ClassPathResource("releases.json"), MediaType.APPLICATION_JSON));
		return new ReleaseSchedule(buildType, restBuilder.build()).releasesBetween(START, END);
	}

	private Library library(String name, String version) {
		return new Library(name, null, DependencyVersion.parse(version), null, null, null, null, null, null, null, null,
				null);
	}

}
