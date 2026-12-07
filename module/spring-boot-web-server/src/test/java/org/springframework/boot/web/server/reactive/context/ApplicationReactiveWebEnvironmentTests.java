/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server.reactive.context;

import org.springframework.boot.AbstractApplicationEnvironmentTests;
import org.springframework.core.env.StandardEnvironment;

/**
 * Tests for {@link ApplicationReactiveWebEnvironment}.
 *
 * @author Phillip Webb
 */
class ApplicationReactiveWebEnvironmentTests extends AbstractApplicationEnvironmentTests {

	@Override
	protected StandardEnvironment createEnvironment() {
		return new ApplicationReactiveWebEnvironment();
	}

}
