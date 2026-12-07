/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jetty.autoconfigure.actuate.web.server;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link JettyManagementServerProperties}.
 *
 * @author Andy Wilkinson
 */
class JettyManagementServerPropertiesTests {

	@Test
	void accessLogsArePrefixedByDefault() {
		JettyManagementServerProperties properties = new JettyManagementServerProperties();
		assertThat(properties.getAccesslog().getPrefix()).isEqualTo("management_");
	}

}
