/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link PingHealthIndicator}.
 *
 * @author Phillip Webb
 */
class PingHealthIndicatorTests {

	@Test
	void indicatesUp() {
		PingHealthIndicator healthIndicator = new PingHealthIndicator();
		assertThat(healthIndicator.health().getStatus()).isEqualTo(Status.UP);
	}

}
