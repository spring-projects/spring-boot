/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link RemoteIp}.
 *
 * @author Phillip Webb
 */
class RemoteIpTests {

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void createWhenUsageIsNullThrowsException() {
		assertThatIllegalArgumentException().isThrownBy(() -> new RemoteIp(null, null, null))
			.withMessage("'usage' must not be null");

	}

}
