/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context.filter;

import org.junit.platform.commons.annotation.Testable;

import org.springframework.context.annotation.Configuration;

@Testable
public abstract class AbstractJupiterTestWithConfigAndTestable {

	@Configuration(proxyBeanMethods = false)
	static class Config {

	}

}
