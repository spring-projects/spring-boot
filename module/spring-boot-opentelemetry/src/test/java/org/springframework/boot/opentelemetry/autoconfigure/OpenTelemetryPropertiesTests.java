/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure;

import org.junit.jupiter.api.Test;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.ClassPathExclusions;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * Tests for {@link OpenTelemetryProperties}.
 *
 * @author Moritz Halbritter
 */
class OpenTelemetryPropertiesTests {

	private final ApplicationContextRunner runner = new ApplicationContextRunner().withPropertyValues(
			"management.opentelemetry.resource-attributes.a=alpha",
			"management.opentelemetry.resource-attributes.b=beta");

	@Test
	@ClassPathExclusions("opentelemetry-sdk-*")
	void shouldNotDependOnOpenTelemetrySdk() {
		this.runner.withUserConfiguration(TestConfiguration.class).run((context) -> {
			OpenTelemetryProperties properties = context.getBean(OpenTelemetryProperties.class);
			assertThat(properties.getResourceAttributes()).containsOnly(entry("a", "alpha"), entry("b", "beta"));
		});
	}

	@Configuration(proxyBeanMethods = false)
	@EnableConfigurationProperties(OpenTelemetryProperties.class)
	private static final class TestConfiguration {

	}

}
