/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link HttpClientSettingsProperties}.
 *
 * @author FRANKSTEIN11
 */
class HttpClientSettingsPropertiesTests {

	@Test
	void sslIsDisabledByDefault() {
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		assertThat(properties.getSsl().isEnabled()).isFalse();
	}

	@Test
	void sslIsEnabledWhenEnabledIsTrue() {
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(true);
		assertThat(properties.getSsl().isEnabled()).isTrue();
	}

	@Test
	void sslIsEnabledWhenBundleIsSet() {
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setBundle("test-bundle");
		assertThat(properties.getSsl().isEnabled()).isTrue();
	}

	@Test
	void sslIsDisabledWhenBundleIsEmpty() {
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setBundle("");
		assertThat(properties.getSsl().isEnabled()).isFalse();
	}

	@Test
	void sslIsDisabledWhenEnabledIsFalseAndBundleIsSet() {
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(false);
		properties.getSsl().setBundle("test-bundle");
		assertThat(properties.getSsl().isEnabled()).isFalse();
	}

	static class TestHttpClientSettingsProperties extends HttpClientSettingsProperties {

	}

}
