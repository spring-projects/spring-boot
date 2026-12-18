/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure.service;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.HttpRedirects;
import org.springframework.boot.http.client.autoconfigure.ApiversionProperties;
import org.springframework.boot.http.client.autoconfigure.HttpClientProperties;
import org.springframework.boot.http.client.autoconfigure.service.HttpServiceClientProperties.HttpServiceClientPropertiesRuntimeHints;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link HttpServiceClientProperties}.
 *
 * @author Phillip Webb
 */
class HttpServiceClientPropertiesTests {

	@Test
	void bindProperties() {
		MockEnvironment environment = new MockEnvironment();
		environment.setProperty("spring.http.serviceclient.c1.base-url", "https://example.com/olga");
		environment.setProperty("spring.http.serviceclient.c1.default-header.secure", "very,somewhat");
		environment.setProperty("spring.http.serviceclient.c1.default-header.test", "true");
		environment.setProperty("spring.http.serviceclient.c1.redirects", "dont-follow");
		environment.setProperty("spring.http.serviceclient.c1.connect-timeout", "10s");
		environment.setProperty("spring.http.serviceclient.c1.read-timeout", "20s");
		environment.setProperty("spring.http.serviceclient.c1.ssl.enabled", "true");
		environment.setProperty("spring.http.serviceclient.c1.ssl.bundle", "usual");
		environment.setProperty("spring.http.serviceclient.c2.base-url", "https://example.com/rossen");
		environment.setProperty("spring.http.serviceclient.c2.ssl.enabled", "false");
		environment.setProperty("spring.http.serviceclient.c2.ssl.bundle", "unused");
		environment.setProperty("spring.http.serviceclient.c3.base-url", "https://example.com/phil");
		HttpServiceClientProperties properties = HttpServiceClientProperties.bind(environment);
		HttpClientProperties c1 = properties.get("c1");
		assertThat(c1).isNotNull();
		assertThat(c1.getBaseUrl()).isEqualTo("https://example.com/olga");
		assertThat(c1.getDefaultHeader()).containsOnly(Map.entry("secure", List.of("very", "somewhat")),
				Map.entry("test", List.of("true")));
		assertThat(c1.getRedirects()).isEqualTo(HttpRedirects.DONT_FOLLOW);
		assertThat(c1.getConnectTimeout()).isEqualTo(Duration.ofSeconds(10));
		assertThat(c1.getReadTimeout()).isEqualTo(Duration.ofSeconds(20));
		assertThat(c1.getSsl().isEnabled()).isTrue();
		assertThat(c1.getSsl().getBundle()).isEqualTo("usual");
		HttpClientProperties c2 = properties.get("c2");
		assertThat(c2).isNotNull();
		assertThat(c2.getBaseUrl()).isEqualTo("https://example.com/rossen");
		assertThat(c2.getSsl().isEnabled()).isFalse();
		assertThat(c2.getSsl().getBundle()).isEqualTo("unused");
		HttpClientProperties c3 = properties.get("c3");
		assertThat(c3).isNotNull();
		assertThat(c3.getBaseUrl()).isEqualTo("https://example.com/phil");
		assertThat(properties.get("c4")).isNull();

	}

	@Test
	void registersHintsForBindingOfHttpClientProperties() {
		RuntimeHints hints = new RuntimeHints();
		new HttpServiceClientPropertiesRuntimeHints().registerHints(hints, getClass().getClassLoader());
		assertThat(RuntimeHintsPredicates.reflection().onType(HttpClientProperties.class)).accepts(hints);
		assertThat(RuntimeHintsPredicates.reflection().onType(ApiversionProperties.class)).accepts(hints);
		assertThat(RuntimeHintsPredicates.reflection().onType(ApiversionProperties.Insert.class)).accepts(hints);
	}

	@Configuration
	@EnableConfigurationProperties(HttpServiceClientProperties.class)
	static class PropertiesConfiguration {

	}

}
