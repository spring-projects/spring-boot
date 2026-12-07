/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

/**
 * Tests for {@link CompositeHealthContributorAdapter}.
 *
 * @author Phillip Webb
 */
class CompositeHealthContributorAdapterTests extends HealthContributorsAdapterTests {

	@Override
	protected CompositeHealthContributorAdapter createAdapter(CompositeHealthContributor delegate) {
		return new CompositeHealthContributorAdapter(delegate);
	}

}
