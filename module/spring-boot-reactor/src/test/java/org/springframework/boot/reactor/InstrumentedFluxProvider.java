/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.reactor;

import reactor.core.publisher.Flux;

/**
 * Utility class that should be instrumented by the reactor debug agent.
 *
 * @author Brian Clozel
 * @see ReactorEnvironmentPostProcessorTests
 */
class InstrumentedFluxProvider {

	Flux<Integer> newFluxJust() {
		return Flux.just(1);
	}

}
