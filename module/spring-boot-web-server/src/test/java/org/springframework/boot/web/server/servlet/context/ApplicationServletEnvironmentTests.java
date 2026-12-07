/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server.servlet.context;

import org.springframework.boot.AbstractApplicationEnvironmentTests;
import org.springframework.boot.web.context.servlet.ApplicationServletEnvironment;
import org.springframework.core.env.StandardEnvironment;

/**
 * Tests for {@link ApplicationServletEnvironment}.
 *
 * @author Phillip Webb
 */
class ApplicationServletEnvironmentTests extends AbstractApplicationEnvironmentTests {

	@Override
	protected StandardEnvironment createEnvironment() {
		return new ApplicationServletEnvironment();
	}

}
