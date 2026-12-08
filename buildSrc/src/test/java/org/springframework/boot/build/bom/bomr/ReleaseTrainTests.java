/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import org.junit.jupiter.api.Test;

import org.springframework.boot.build.bom.Library;
import org.springframework.boot.build.bom.Library.FirstParty;
import org.springframework.boot.build.bom.bomr.github.GitHub;
import org.springframework.boot.build.bom.bomr.github.GitHubRepository;
import org.springframework.boot.build.bom.bomr.version.DependencyVersion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ReleaseTrain}.
 *
 * @author Stephane Nicoll
 */
class ReleaseTrainTests {

	private static final String RELEASE_VERSIONS = """
			{
				"reactor": ["2025.0.10", "2026.0.1"],
				"spring-framework": ["7.1.1", "7.0.12.1", "6.2.23", "7.0.12"]
			}
			""";

	@Test
	void getName() {
		assertThat(releaseTrain("2026.12.17", RELEASE_VERSIONS).getName()).isEqualTo("2026.12.17");
	}

	@Test
	void getVersionsReturnsSortedVersionsOfLibrary() {
		assertThat(releaseTrain("2026.12.17", RELEASE_VERSIONS)
			.getVersions(firstPartyLibrary("Spring Framework", "spring-framework"))).map(DependencyVersion::toString)
			.containsExactly("6.2.23", "7.0.12", "7.0.12.1", "7.1.1");
	}

	@Test
	void getVersionsUsesReleaseTrainIdOfLibrary() {
		assertThat(
				releaseTrain("2026.12.17", RELEASE_VERSIONS).getVersions(firstPartyLibrary("Reactor Bom", "reactor")))
			.map(DependencyVersion::toString)
			.containsExactly("2025.0.10", "2026.0.1");
	}

	@Test
	void getVersionsWhenLibraryIsNotPartOfReleaseTrainReturnsEmptySet() {
		assertThat(releaseTrain("2026.12.17", RELEASE_VERSIONS)
			.getVersions(firstPartyLibrary("Spring Session", "spring-session"))).isEmpty();
	}

	@Test
	void getVersionsWhenLibraryIsNotFirstPartyReturnsEmptySet() {
		assertThat(releaseTrain("2026.12.17", RELEASE_VERSIONS).getVersions(library("Spring Framework", null)))
			.isEmpty();
	}

	private static ReleaseTrain releaseTrain(String id, String releaseVersionsJson) {
		GitHub gitHub = mock(GitHub.class);
		GitHubRepository repository = mock(GitHubRepository.class);
		given(gitHub.getRepository("spring-io", "release-train")).willReturn(repository);
		given(repository.getContent("release-versions.json", id)).willReturn(releaseVersionsJson);
		return new ReleaseTrain(gitHub, id);
	}

	private Library firstPartyLibrary(String name, String releaseTrainId) {
		return library(name, new FirstParty(releaseTrainId));
	}

	private Library library(String name, FirstParty firstParty) {
		return new Library(name, null, DependencyVersion.parse("1.0.0"), null, null, null, firstParty, null, null, null,
				null, null);
	}

}
