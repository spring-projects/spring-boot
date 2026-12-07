/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;

/**
 * Tests for {@link TomcatMetricsBinder}.
 *
 * @author Andy Wilkinson
 */
class TomcatMetricsBinderTests {

	private final MeterRegistry meterRegistry = mock(MeterRegistry.class);

	@Test
	void destroySucceedsWhenCalledBeforeApplicationHasStarted() {
		new TomcatMetricsBinder(this.meterRegistry).destroy();
	}

}
