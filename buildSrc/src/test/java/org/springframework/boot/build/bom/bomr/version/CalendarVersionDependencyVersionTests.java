/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr.version;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link CalendarVersionDependencyVersion}.
 *
 * @author Andy Wilkinson
 */
class CalendarVersionDependencyVersionTests {

	@Test
	void parseWhenVersionIsNotACalendarVersionShouldReturnNull() {
		assertThat(version("1.2.3")).isNull();
	}

	@Test
	void parseWhenVersionIsACalendarVersionShouldReturnAVersion() {
		assertThat(version("2020.0.0")).isNotNull();
	}

	@Test
	void isSameMajorWhenSameMajorAndMinorShouldReturnTrue() {
		assertThat(version("2020.0.0").isSameMajor(version("2020.0.1"))).isTrue();
	}

	@Test
	void isSameMajorWhenSameMajorShouldReturnTrue() {
		assertThat(version("2020.0.0").isSameMajor(version("2020.1.0"))).isTrue();
	}

	@Test
	void isSameMajorWhenDifferentMajorShouldReturnFalse() {
		assertThat(version("2020.0.0").isSameMajor(version("2021.0.0"))).isFalse();
	}

	@Test
	void isSameMinorWhenSameMinorShouldReturnTrue() {
		assertThat(version("2020.0.0").isSameMinor(version("2020.0.1"))).isTrue();
	}

	@Test
	void isSameMinorWhenDifferentMinorShouldReturnFalse() {
		assertThat(version("2020.0.0").isSameMinor(version("2020.1.0"))).isFalse();
	}

	@Test
	void calendarVersionIsNotSameMajorAsReleaseTrainVersion() {
		assertThat(version("2020.0.0").isSameMajor(releaseTrainVersion("Aluminium-RELEASE"))).isFalse();
	}

	@Test
	void calendarVersionIsNotSameMinorAsReleaseTrainVersion() {
		assertThat(version("2020.0.0").isSameMinor(releaseTrainVersion("Aluminium-RELEASE"))).isFalse();
	}

	private ReleaseTrainDependencyVersion releaseTrainVersion(String version) {
		return ReleaseTrainDependencyVersion.parse(version);
	}

	private CalendarVersionDependencyVersion version(String version) {
		return CalendarVersionDependencyVersion.parse(version);
	}

}
