/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

/**
 * Auto-configured {@link HealthIndicator} that always returns {@link Status#UP}.
 *
 * @author Dave Syer
 * @author Christian Dupuis
 * @since 4.0.0
 * @see Status#UP
 */
public class PingHealthIndicator extends AbstractHealthIndicator {

	@Override
	protected void doHealthCheck(Health.Builder builder) throws Exception {
		builder.up();
	}

}
