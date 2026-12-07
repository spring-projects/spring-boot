/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot;

import org.springframework.core.env.StandardEnvironment;

/**
 * Tests for {@link ApplicationEnvironment}.
 *
 * @author Phillip Webb
 */
class ApplicationEnvironmentTests extends AbstractApplicationEnvironmentTests {

	@Override
	protected StandardEnvironment createEnvironment() {
		return new ApplicationEnvironment();
	}

}
