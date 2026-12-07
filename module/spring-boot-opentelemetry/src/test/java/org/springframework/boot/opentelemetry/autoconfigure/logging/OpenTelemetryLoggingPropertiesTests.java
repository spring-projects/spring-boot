/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure.logging;

import io.opentelemetry.sdk.logs.LogLimits;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link OpenTelemetryLoggingProperties}.
 *
 * @author Moritz Halbritter
 */
class OpenTelemetryLoggingPropertiesTests {

	@Test
	void defaultValuesAreConsistent() {
		OpenTelemetryLoggingProperties.Limits limits = new OpenTelemetryLoggingProperties.Limits();
		LogLimits defaults = LogLimits.getDefault();
		assertThat(limits.getMaxAttributeValueLength()).isEqualTo(defaults.getMaxAttributeValueLength());
		assertThat(limits.getMaxAttributes()).isEqualTo(defaults.getMaxNumberOfAttributes());
	}

}
