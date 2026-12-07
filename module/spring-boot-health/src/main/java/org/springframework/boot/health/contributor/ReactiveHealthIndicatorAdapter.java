/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

import org.jspecify.annotations.Nullable;

/**
 * Adapts a {@link ReactiveHealthIndicator} to a {@link HealthIndicator}.
 *
 * @author Phillip Webb
 * @see ReactiveHealthIndicator#asHealthContributor()
 */
class ReactiveHealthIndicatorAdapter implements HealthIndicator {

	private final ReactiveHealthIndicator delegate;

	ReactiveHealthIndicatorAdapter(ReactiveHealthIndicator indicator) {
		this.delegate = indicator;
	}

	@Override
	public @Nullable Health health(boolean includeDetails) {
		return this.delegate.health(includeDetails).block();
	}

	@Override
	public @Nullable Health health() {
		return this.delegate.health().block();
	}

}
