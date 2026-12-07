/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

/**
 * Adapts a {@link CompositeReactiveHealthContributor} to a
 * {@link CompositeHealthContributor}.
 *
 * @author Phillip Webb
 * @see CompositeReactiveHealthContributor#asHealthContributor()
 */
class CompositeReactiveHealthContributorAdapter extends ReactiveHealthContributorsAdapter
		implements CompositeHealthContributor {

	CompositeReactiveHealthContributorAdapter(ReactiveHealthContributors delegate) {
		super(delegate);
	}

}
