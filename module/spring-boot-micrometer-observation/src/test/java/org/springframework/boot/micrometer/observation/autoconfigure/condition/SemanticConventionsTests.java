/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.observation.autoconfigure.condition;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SemanticConventions}.
 *
 * @author Andy Wilkinson
 */
class SemanticConventionsTests {

	@Test
	void exactMatch() {
		MockEnvironment environment = new MockEnvironment();
		TestPropertyValues.of("management.observations.conventions=MICROMETER").applyTo(environment);
		assertThat(SemanticConventions.MICROMETER.isActive(environment)).isTrue();
		assertThat(SemanticConventions.OPEN_TELEMETRY.isActive(environment)).isFalse();
	}

	@Test
	void caseInsensitiveMatch() {
		MockEnvironment environment = new MockEnvironment();
		TestPropertyValues.of("management.observations.conventions=open_telemetry").applyTo(environment);
		assertThat(SemanticConventions.MICROMETER.isActive(environment)).isFalse();
		assertThat(SemanticConventions.OPEN_TELEMETRY.isActive(environment)).isTrue();
	}

	@Test
	void ignoresUnderscoreMatch() {
		MockEnvironment environment = new MockEnvironment();
		TestPropertyValues.of("management.observations.conventions=opentelemetry").applyTo(environment);
		assertThat(SemanticConventions.MICROMETER.isActive(environment)).isFalse();
		assertThat(SemanticConventions.OPEN_TELEMETRY.isActive(environment)).isTrue();
	}

	@Test
	void ignoresDashMatch() {
		MockEnvironment environment = new MockEnvironment();
		TestPropertyValues.of("management.observations.conventions=open-telemetry").applyTo(environment);
		assertThat(SemanticConventions.MICROMETER.isActive(environment)).isFalse();
		assertThat(SemanticConventions.OPEN_TELEMETRY.isActive(environment)).isTrue();
	}

}
