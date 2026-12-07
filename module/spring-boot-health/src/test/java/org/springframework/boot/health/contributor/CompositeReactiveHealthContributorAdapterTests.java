/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

/**
 * Tests for {@link CompositeReactiveHealthContributorAdapter}.
 *
 * @author Phillip Webb
 */
class CompositeReactiveHealthContributorAdapterTests extends ReactiveHealthContributorsAdapterTests {

	@Override
	protected CompositeReactiveHealthContributorAdapter createAdapter(CompositeReactiveHealthContributor delegate) {
		return new CompositeReactiveHealthContributorAdapter(delegate);
	}

}
