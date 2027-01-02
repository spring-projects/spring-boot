/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.web;

import org.junit.jupiter.api.Test;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.web.error.ErrorAttributeOptions.KeyFormat;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Binding tests for {@link ErrorProperties}.
 *
 * @author Jashanpreet Singh
 */
class WebPropertiesErrorBindingTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withUserConfiguration(TestConfiguration.class);

	@Test
	void keyFormatDefaultsToCamelCase() {
		this.contextRunner.run((context) -> {
			assertThat(context).hasSingleBean(WebProperties.class);
			assertThat(context.getBean(WebProperties.class).getError().getKeyFormat()).isEqualTo(KeyFormat.CAMEL_CASE);
		});
	}

	@Test
	void keyFormatCanBeSetToSnakeCase() {
		this.contextRunner.withPropertyValues("spring.web.error.key-format=snake_case").run((context) -> {
			assertThat(context).hasSingleBean(WebProperties.class);
			assertThat(context.getBean(WebProperties.class).getError().getKeyFormat()).isEqualTo(KeyFormat.SNAKE_CASE);
		});
	}

	@Test
	void keyFormatCanBeSetToKebabCase() {
		this.contextRunner.withPropertyValues("spring.web.error.key-format=kebab-case").run((context) -> {
			assertThat(context).hasSingleBean(WebProperties.class);
			assertThat(context.getBean(WebProperties.class).getError().getKeyFormat()).isEqualTo(KeyFormat.KEBAB_CASE);
		});
	}

	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(WebProperties.class)
	static class TestConfiguration {

	}

}
