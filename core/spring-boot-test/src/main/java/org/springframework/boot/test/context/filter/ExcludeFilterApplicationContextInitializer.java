/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context.filter;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * {@link ApplicationContextInitializer} to register the {@link TestTypeExcludeFilter} for
 * when {@link SpringApplication#from} is being used with the test classpath.
 *
 * @author Phillip Webb
 */
class ExcludeFilterApplicationContextInitializer
		implements ApplicationContextInitializer<ConfigurableApplicationContext> {

	@Override
	public void initialize(ConfigurableApplicationContext applicationContext) {
		TestTypeExcludeFilter.registerWith(applicationContext.getBeanFactory());
	}

}
