/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat.autoconfigure.actuate.web.server;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link TomcatManagementServerProperties}.
 *
 * @author Andy Wilkinson
 */
class TomcatManagementServerPropertiesTests {

	@Test
	void accessLogsArePrefixedByDefault() {
		TomcatManagementServerProperties properties = new TomcatManagementServerProperties();
		assertThat(properties.getAccesslog().getPrefix()).isEqualTo("management_");
	}

}
