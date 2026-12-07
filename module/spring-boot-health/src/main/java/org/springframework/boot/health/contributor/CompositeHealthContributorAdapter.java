/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

/**
 * Adapts a {@link CompositeHealthContributor} to a
 * {@link CompositeReactiveHealthContributor}.
 *
 * @author Phillip Webb
 * @see ReactiveHealthContributor#adapt(HealthContributor)
 */
class CompositeHealthContributorAdapter extends HealthContributorsAdapter
		implements CompositeReactiveHealthContributor {

	CompositeHealthContributorAdapter(HealthContributors delegate) {
		super(delegate);
	}

}
