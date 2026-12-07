/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.metrics.autoconfigure;

import java.util.List;

import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.composite.CompositeMeterRegistry;

/**
 * Specialization of {@link CompositeMeterRegistry} used to identify the auto-configured
 * composite.
 *
 * @author Andy Wilkinson
 */
class AutoConfiguredCompositeMeterRegistry extends CompositeMeterRegistry {

	AutoConfiguredCompositeMeterRegistry(Clock clock, List<MeterRegistry> registries) {
		super(clock, registries);
	}

}
