/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.metrics.autoconfigure.export.stackdriver;

import io.micrometer.stackdriver.StackdriverConfig;
import org.junit.jupiter.api.Test;

import org.springframework.boot.micrometer.metrics.autoconfigure.export.properties.StepRegistryPropertiesTests;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link StackdriverProperties}.
 *
 * @author Johannes Graf
 */
class StackdriverPropertiesTests extends StepRegistryPropertiesTests {

	@Test
	void defaultValuesAreConsistent() {
		StackdriverProperties properties = new StackdriverProperties();
		StackdriverConfig config = (key) -> null;
		assertStepRegistryDefaultValues(properties, config);
		assertThat(properties.getResourceType()).isEqualTo(config.resourceType());
		assertThat(properties.isUseSemanticMetricTypes()).isEqualTo(config.useSemanticMetricTypes());
		assertThat(properties.getMetricTypePrefix()).isEqualTo(config.metricTypePrefix());
	}

}
