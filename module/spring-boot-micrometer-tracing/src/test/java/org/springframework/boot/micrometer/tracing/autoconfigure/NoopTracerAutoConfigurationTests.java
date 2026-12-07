/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.autoconfigure;

import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link NoopTracerAutoConfiguration}.
 *
 * @author Moritz Halbritter
 */
class NoopTracerAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(NoopTracerAutoConfiguration.class));

	@Test
	void shouldSupplyNoopTracer() {
		this.contextRunner.run((context) -> {
			assertThat(context).hasSingleBean(Tracer.class);
			Tracer tracer = context.getBean(Tracer.class);
			assertThat(tracer).isEqualTo(Tracer.NOOP);
		});
	}

	@Test
	void shouldBackOffOnCustomTracer() {
		this.contextRunner.withUserConfiguration(CustomTracerConfiguration.class).run((context) -> {
			assertThat(context).hasSingleBean(Tracer.class);
			assertThat(context).hasBean("customTracer");
			Tracer tracer = context.getBean(Tracer.class);
			assertThat(tracer).isNotEqualTo(Tracer.NOOP);
		});
	}

	@Test
	void shouldBackOffIfMicrometerTracingIsMissing() {
		this.contextRunner.withClassLoader(new FilteredClassLoader("io.micrometer.tracing"))
			.run((context) -> assertThat(context).doesNotHaveBean(Tracer.class));

	}

	@Configuration(proxyBeanMethods = false)
	private static final class CustomTracerConfiguration {

		@Bean
		Tracer customTracer() {
			return mock(Tracer.class);
		}

	}

}
