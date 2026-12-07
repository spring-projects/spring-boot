/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context.filter;

import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Abstract test with nest {@code @Configuration} and {@code @RunWith} used by
 * {@link TestTypeExcludeFilter}.
 *
 * @author Phillip Webb
 */
@ExtendWith(SpringExtension.class)
public abstract class AbstractTestWithConfigAndRunWith {

	@Configuration(proxyBeanMethods = false)
	static class Config {

	}

}
