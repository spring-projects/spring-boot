/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.metrics.autoconfigure.export.otlp;

import io.micrometer.registry.otlp.OtlpConfig;
import org.junit.jupiter.api.Test;

import org.springframework.boot.micrometer.metrics.autoconfigure.export.properties.StepRegistryPropertiesTests;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link OtlpMetricsProperties}.
 *
 * @author Eddú Meléndez
 */
class OtlpMetricsPropertiesTests extends StepRegistryPropertiesTests {

	@Test
	void defaultValuesAreConsistent() {
		OtlpMetricsProperties properties = new OtlpMetricsProperties();
		OtlpConfig config = OtlpConfig.DEFAULT;
		assertStepRegistryDefaultValues(properties, config);
		assertThat(properties.getAggregationTemporality()).isSameAs(config.aggregationTemporality());
		assertThat(properties.getCompressionMode()).isSameAs(config.compressionMode());
		assertThat(properties.getHistogramFlavor()).isSameAs(config.histogramFlavor());
		assertThat(properties.getMaxScale()).isEqualTo(config.maxScale());
		assertThat(properties.getMaxBucketCount()).isEqualTo(config.maxBucketCount());
		assertThat(properties.getBaseTimeUnit()).isSameAs(config.baseTimeUnit());
		assertThat(properties.getMeter()).isEmpty();
	}

}
