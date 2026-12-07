/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.metrics.startup;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.TimeGauge;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link StartupTimeMetricsListener}.
 *
 * @author Chris Bono
 */
class StartupTimeMetricsListenerTests {

	private MeterRegistry registry;

	private StartupTimeMetricsListener listener;

	@BeforeEach
	void setup() {
		this.registry = new SimpleMeterRegistry();
		this.listener = new StartupTimeMetricsListener(this.registry);
	}

	@Test
	void metricsRecordedWithoutCustomTags() {
		this.listener.onApplicationEvent(applicationStartedEvent(2000L));
		this.listener.onApplicationEvent(applicationReadyEvent(2200L));
		assertMetricExistsWithValue("application.started.time", 2000L);
		assertMetricExistsWithValue("application.ready.time", 2200L);
	}

	@Test
	void metricsRecordedWithCustomTagsAndMetricNames() {
		Tags tags = Tags.of("foo", "bar");
		this.listener = new StartupTimeMetricsListener(this.registry, "m1", "m2", tags);
		this.listener.onApplicationEvent(applicationStartedEvent(1000L));
		this.listener.onApplicationEvent(applicationReadyEvent(1050L));
		assertMetricExistsWithCustomTagsAndValue("m1", tags, 1000L);
		assertMetricExistsWithCustomTagsAndValue("m2", tags, 1050L);
	}

	@Test
	void metricRecordedWithoutMainAppClassTag() {
		SpringApplication application = mock(SpringApplication.class);
		this.listener.onApplicationEvent(new ApplicationStartedEvent(application, new String[0],
				mock(ConfigurableApplicationContext.class), Duration.ofSeconds(2)));
		TimeGauge applicationStartedGauge = this.registry.find("application.started.time").timeGauge();
		assertThat(applicationStartedGauge).isNotNull();
		assertThat(applicationStartedGauge.getId().getTags()).isEmpty();
	}

	@Test
	void metricRecordedWithoutMainAppClassTagAndAdditionalTags() {
		SpringApplication application = mock(SpringApplication.class);
		Tags tags = Tags.of("foo", "bar");
		this.listener = new StartupTimeMetricsListener(this.registry, "started", "ready", tags);
		this.listener.onApplicationEvent(new ApplicationReadyEvent(application, new String[0],
				mock(ConfigurableApplicationContext.class), Duration.ofSeconds(2)));
		TimeGauge applicationReadyGauge = this.registry.find("ready").timeGauge();
		assertThat(applicationReadyGauge).isNotNull();
		assertThat(applicationReadyGauge.getId().getTags()).containsExactlyElementsOf(tags);
	}

	@Test
	void metricsNotRecordedWhenStartupTimeNotAvailable() {
		this.listener.onApplicationEvent(applicationStartedEvent(null));
		this.listener.onApplicationEvent(applicationReadyEvent(null));
		assertThat(this.registry.find("application.started.time").timeGauge()).isNull();
		assertThat(this.registry.find("application.ready.time").timeGauge()).isNull();
	}

	private ApplicationStartedEvent applicationStartedEvent(@Nullable Long startupTimeMs) {
		SpringApplication application = mock(SpringApplication.class);
		given(application.getMainApplicationClass()).willAnswer((invocation) -> TestMainApplication.class);
		return new ApplicationStartedEvent(application, new String[0], mock(ConfigurableApplicationContext.class),
				(startupTimeMs != null) ? Duration.ofMillis(startupTimeMs) : null);
	}

	private ApplicationReadyEvent applicationReadyEvent(@Nullable Long startupTimeMs) {
		SpringApplication application = mock(SpringApplication.class);
		given(application.getMainApplicationClass()).willAnswer((invocation) -> TestMainApplication.class);
		return new ApplicationReadyEvent(application, new String[0], mock(ConfigurableApplicationContext.class),
				(startupTimeMs != null) ? Duration.ofMillis(startupTimeMs) : null);
	}

	private void assertMetricExistsWithValue(String metricName, long expectedValueInMillis) {
		assertMetricExistsWithCustomTagsAndValue(metricName, Tags.empty(), expectedValueInMillis);
	}

	private void assertMetricExistsWithCustomTagsAndValue(String metricName, Tags expectedCustomTags,
			Long expectedValueInMillis) {
		assertThat(this.registry.find(metricName)
			.tags(Tags.concat(expectedCustomTags, "main.application.class", TestMainApplication.class.getName()))
			.timeGauge()).isNotNull()
			.extracting((m) -> m.value(TimeUnit.MILLISECONDS))
			.isEqualTo(expectedValueInMillis.doubleValue());
	}

	static class TestMainApplication {

	}

}
