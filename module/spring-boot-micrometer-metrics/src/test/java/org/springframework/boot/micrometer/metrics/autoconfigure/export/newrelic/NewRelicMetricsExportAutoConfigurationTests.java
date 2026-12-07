/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.metrics.autoconfigure.export.newrelic;

import io.micrometer.core.instrument.Clock;
import io.micrometer.newrelic.NewRelicClientProvider;
import io.micrometer.newrelic.NewRelicConfig;
import io.micrometer.newrelic.NewRelicMeterRegistry;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 *
 * Tests for {@link NewRelicMetricsExportAutoConfiguration}.
 *
 * @author Andy Wilkinson
 * @author Stephane Nicoll
 */
class NewRelicMetricsExportAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(NewRelicMetricsExportAutoConfiguration.class));

	@Test
	void backsOffWithoutAClock() {
		this.contextRunner.run((context) -> assertThat(context).doesNotHaveBean(NewRelicMeterRegistry.class));
	}

	@Test
	void failsWithoutAnApiKey() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.account-id=12345")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void failsWithoutAnAccountId() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void failsToAutoConfigureWithoutEventType() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345",
					"management.newrelic.metrics.export.event-type=")
			.run((context) -> assertThat(context).hasFailed());
	}

	@Test
	void autoConfiguresWithEventTypeOverridden() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345",
					"management.newrelic.metrics.export.event-type=wxyz")
			.run((context) -> assertThat(context).hasSingleBean(NewRelicMeterRegistry.class)
				.hasSingleBean(Clock.class)
				.hasSingleBean(NewRelicConfig.class));
	}

	@Test
	void autoConfiguresWithMeterNameEventTypeEnabledAndWithoutEventType() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345",
					"management.newrelic.metrics.export.event-type=",
					"management.newrelic.metrics.export.meter-name-event-type-enabled=true")
			.run((context) -> assertThat(context).hasSingleBean(NewRelicMeterRegistry.class)
				.hasSingleBean(Clock.class)
				.hasSingleBean(NewRelicConfig.class));
	}

	@Test
	void autoConfiguresWithAccountIdAndApiKey() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345")
			.run((context) -> assertThat(context).hasSingleBean(NewRelicMeterRegistry.class)
				.hasSingleBean(Clock.class)
				.hasSingleBean(NewRelicConfig.class));
	}

	@Test
	void autoConfigurationCanBeDisabledWithDefaultsEnabledProperty() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.defaults.metrics.export.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(NewRelicMeterRegistry.class)
				.doesNotHaveBean(NewRelicConfig.class));
	}

	@Test
	void autoConfigurationCanBeDisabledWithSpecificEnabledProperty() {
		this.contextRunner.withUserConfiguration(BaseConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(NewRelicMeterRegistry.class)
				.doesNotHaveBean(NewRelicConfig.class));
	}

	@Test
	void allowsConfigToBeCustomized() {
		this.contextRunner.withUserConfiguration(CustomConfigConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345")
			.run((context) -> assertThat(context).hasSingleBean(NewRelicConfig.class).hasBean("customConfig"));
	}

	@Test
	void allowsRegistryToBeCustomized() {
		this.contextRunner.withUserConfiguration(CustomRegistryConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345")
			.run((context) -> assertThat(context).hasSingleBean(NewRelicMeterRegistry.class).hasBean("customRegistry"));
	}

	@Test
	void allowsClientProviderToBeCustomized() {
		this.contextRunner.withUserConfiguration(CustomClientProviderConfiguration.class)
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=12345")
			.run((context) -> {
				assertThat(context).hasSingleBean(NewRelicMeterRegistry.class);
				assertThat(context.getBean(NewRelicMeterRegistry.class)).hasFieldOrPropertyWithValue("clientProvider",
						context.getBean("customClientProvider"));
			});
	}

	@Test
	void stopsMeterRegistryWhenContextIsClosed() {
		this.contextRunner
			.withPropertyValues("management.newrelic.metrics.export.api-key=abcde",
					"management.newrelic.metrics.export.account-id=abcde")
			.withUserConfiguration(BaseConfiguration.class)
			.run((context) -> {
				NewRelicMeterRegistry registry = context.getBean(NewRelicMeterRegistry.class);
				assertThat(registry.isClosed()).isFalse();
				context.close();
				assertThat(registry.isClosed()).isTrue();
			});
	}

	@Configuration(proxyBeanMethods = false)
	static class BaseConfiguration {

		@Bean
		Clock customClock() {
			return Clock.SYSTEM;
		}

	}

	@Configuration(proxyBeanMethods = false)
	@Import(BaseConfiguration.class)
	static class CustomConfigConfiguration {

		@Bean
		NewRelicConfig customConfig() {
			return (key) -> {
				if ("newrelic.accountId".equals(key)) {
					return "abcde";
				}
				if ("newrelic.apiKey".equals(key)) {
					return "12345";
				}
				return null;
			};
		}

	}

	@Configuration(proxyBeanMethods = false)
	@Import(BaseConfiguration.class)
	static class CustomRegistryConfiguration {

		@Bean
		NewRelicMeterRegistry customRegistry(NewRelicConfig config, Clock clock) {
			return new NewRelicMeterRegistry(config, clock);
		}

	}

	@Configuration(proxyBeanMethods = false)
	@Import(BaseConfiguration.class)
	static class CustomClientProviderConfiguration {

		@Bean
		NewRelicClientProvider customClientProvider() {
			return mock(NewRelicClientProvider.class);
		}

	}

}
