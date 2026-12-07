/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.autoconfigure.actuate.endpoint;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.boot.health.autoconfigure.actuate.endpoint.HealthEndpointConfiguration.HealthEndpointGroupMembershipValidator.NoSuchHealthContributorException;

/**
 * An {@link AbstractFailureAnalyzer} that performs analysis of failures caused by a
 * {@link NoSuchHealthContributorException}.
 *
 * @author Moritz Halbritter
 */
class NoSuchHealthContributorFailureAnalyzer extends AbstractFailureAnalyzer<NoSuchHealthContributorException> {

	@Override
	protected FailureAnalysis analyze(Throwable rootFailure, NoSuchHealthContributorException cause) {
		return new FailureAnalysis(cause.getMessage(), "Update your application to correct the invalid configuration.\n"
				+ "You can also set 'management.endpoint.health.validate-group-membership' to false to disable the validation.",
				cause);
	}

}
