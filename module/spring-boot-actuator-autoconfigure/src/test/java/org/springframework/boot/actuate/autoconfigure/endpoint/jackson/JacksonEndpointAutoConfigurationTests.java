/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.endpoint.jackson;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.boot.actuate.endpoint.jackson.EndpointJsonMapper;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link JacksonEndpointAutoConfiguration}.
 *
 * @author Phillip Webb
 */
class JacksonEndpointAutoConfigurationTests {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(JacksonEndpointAutoConfiguration.class));

	@Test
	void endpointJsonMapperWhenNoProperty() {
		this.runner.run((context) -> assertThat(context).hasSingleBean(EndpointJsonMapper.class));
	}

	@Test
	void endpointJsonMapperWhenPropertyTrue() {
		this.runner.withPropertyValues("management.endpoints.jackson.isolated-json-mapper=true")
			.run((context) -> assertThat(context).hasSingleBean(EndpointJsonMapper.class));
	}

	@Test
	void endpointJsonMapperWhenPropertyFalse() {
		this.runner.withPropertyValues("management.endpoints.jackson.isolated-json-mapper=false")
			.run((context) -> assertThat(context).doesNotHaveBean(EndpointJsonMapper.class));
	}

	@Test
	void endpointJsonMapperDoesNotSerializeDatesAsTimestamps() {
		this.runner.run((context) -> {
			JsonMapper jsonMapper = context.getBean(EndpointJsonMapper.class).get();
			Instant now = Instant.now();
			String json = jsonMapper.writeValueAsString(Map.of("timestamp", now));
			assertThat(json).contains(DateTimeFormatter.ISO_INSTANT.format(now));
		});
	}

	@Test
	void endpointJsonMapperDoesNotSerializeDurationsAsTimestamps() {
		this.runner.run((context) -> {
			JsonMapper jsonMapper = context.getBean(EndpointJsonMapper.class).get();
			Duration duration = Duration.ofSeconds(42);
			String json = jsonMapper.writeValueAsString(Map.of("duration", duration));
			assertThat(json).contains(duration.toString());
		});
	}

	@Test
	void endpointJsonMapperDoesNotSerializeNullValues() {
		this.runner.run((context) -> {
			JsonMapper jsonMapper = context.getBean(EndpointJsonMapper.class).get();
			HashMap<String, String> map = new HashMap<>();
			map.put("key", null);
			String json = jsonMapper.writeValueAsString(map);
			assertThat(json).isEqualTo("{}");
		});
	}

	@Configuration(proxyBeanMethods = false)
	static class TestEndpointMapperConfiguration {

		@Bean
		TestEndpointJsonMapper testEndpointJsonMapper() {
			return new TestEndpointJsonMapper();
		}

	}

	static class TestEndpointJsonMapper implements EndpointJsonMapper {

		@Override
		public JsonMapper get() {
			return new JsonMapper();
		}

	}

}
