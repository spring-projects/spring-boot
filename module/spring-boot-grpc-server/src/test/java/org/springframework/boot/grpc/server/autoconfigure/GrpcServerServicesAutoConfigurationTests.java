/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.server.autoconfigure;

import io.grpc.BindableService;
import io.grpc.protobuf.services.ProtoReflectionServiceV1;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.grpc.server.autoconfigure.GrpcServerServicesAutoConfiguration.GrpcServerReflectionServiceConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.assertj.ApplicationContextAssert;
import org.springframework.boot.test.context.assertj.AssertableApplicationContext;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.grpc.server.lifecycle.GrpcServerLifecycle;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link GrpcServerServicesAutoConfiguration}.
 *
 * @author Haris Zujo
 * @author Chris Bono
 * @author Andrey Litvitski
 * @author Phillip Webb
 */
class GrpcServerServicesAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(GrpcServerServicesAutoConfiguration.class))
		.withBean("noopServerLifecycle", GrpcServerLifecycle.class, Mockito::mock)
		.withBean(BindableService.class, Mockito::mock);

	@Nested
	class GrpcServerReflectionServiceConfigurationTests {

		private final ApplicationContextRunner contextRunner = GrpcServerServicesAutoConfigurationTests.this.contextRunner;

		@Test
		void whenAutoConfigurationIsNotSkippedDoesNotCreateReflectionServiceBean() {
			this.contextRunner.run(this::assertThatContextDoesNotHaveReflectionServiceBeans);
		}

		@Test
		void whenGrpcServicesNotOnClasspathAutoConfigurationIsSkipped() {
			this.contextRunner.withClassLoader(new FilteredClassLoader(ProtoReflectionServiceV1.class))
				.run(this::assertThatContextDoesNotHaveReflectionServiceBeans);
		}

		@Test
		void whenNoBindableServiceDefinedAutoConfigurationIsSkipped() {
			new ApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(GrpcServerServicesAutoConfiguration.class))
				.run(this::assertThatContextDoesNotHaveReflectionServiceBeans);
		}

		@Test
		void whenReflectionEnabledPropertyIsTrueAutoConfigurationIsNotSkipped() {
			this.contextRunner.withPropertyValues("spring.grpc.server.reflection.enabled=true")
				.run(this::assertThatContextHasReflectionServiceBeans);
		}

		@Test
		void whenReflectionEnabledPropertyIsFalseAutoConfigurationIsSkipped() {
			this.contextRunner.withPropertyValues("spring.grpc.server.reflection.enabled=false")
				.run(this::assertThatContextDoesNotHaveReflectionServiceBeans);
		}

		@Test
		void whenServerEnabledPropertyIsTrueAndReflectionEnabledPropertyIsMissingAutoConfigurationIsSkipped() {
			this.contextRunner.withPropertyValues("spring.grpc.server.enabled=true")
				.run(this::assertThatContextDoesNotHaveReflectionServiceBeans);
		}

		@Test
		void whenServerEnabledPropertyIsFalseAndReflectionEnabledPropertyIsTrueAutoConfigurationIsSkipped() {
			this.contextRunner
				.withPropertyValues("spring.grpc.server.enabled=false", "spring.grpc.server.reflection.enabled=true")
				.run(this::assertThatContextDoesNotHaveReflectionServiceBeans);
		}

		private ApplicationContextAssert<ConfigurableApplicationContext> assertThatContextHasReflectionServiceBeans(
				AssertableApplicationContext context) {
			return assertThat(context).hasBean("grpcServerReflectionService");
		}

		private void assertThatContextDoesNotHaveReflectionServiceBeans(AssertableApplicationContext context) {
			assertThat(context).doesNotHaveBean("grpcServerReflectionService");
			assertThat(context).doesNotHaveBean(GrpcServerReflectionServiceConfiguration.class);
		}

	}

}
