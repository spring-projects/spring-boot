/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.reactor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ReactorEnvironmentPostProcessor} bounded elastic configuration.
 *
 * @author Minseo Kim
 */
class ReactorEnvironmentPostProcessorBoundedElasticTests {

	private static final String REACTOR_PROPERTY = "reactor.schedulers.defaultBoundedElasticSize";

	@AfterEach
	void cleanup() {
		System.clearProperty(REACTOR_PROPERTY);
	}

	@Test
	void setsBoundedElasticMaxSizeWhenPropertyIsSet() {
		MockEnvironment environment = new MockEnvironment();
		environment.setProperty("spring.reactor.schedulers.boundedelastic.max-size", "500");
		new ReactorEnvironmentPostProcessor().postProcessEnvironment(environment, new SpringApplication());
		assertThat(System.getProperty(REACTOR_PROPERTY)).isEqualTo("500");
	}

	@Test
	void doesNotSetBoundedElasticMaxSizeWhenPropertyIsAbsent() {
		new ReactorEnvironmentPostProcessor().postProcessEnvironment(new MockEnvironment(), new SpringApplication());
		assertThat(System.getProperty(REACTOR_PROPERTY)).isNull();
	}

}
