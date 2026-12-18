/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure;

import java.time.Duration;

import javax.net.ssl.SSLContext;

import org.junit.jupiter.api.Test;

import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.HttpCookieHandling;
import org.springframework.boot.http.client.HttpRedirects;
import org.springframework.boot.ssl.DefaultSslBundleRegistry;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link HttpClientSettingsPropertyMapper}.
 *
 * @author Steve Armstrong
 */
class HttpClientSettingsPropertyMapperTests {

	@Test
	void mapWhenPropertiesIsNullAndBaseSettingsIsNullReturnsDefaults() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		HttpClientSettings result = mapper.map(null);
		assertThat(result).isEqualTo(HttpClientSettings.defaults());
	}

	@Test
	void mapWhenPropertiesIsNullReturnsBaseSettings() {
		HttpClientSettings baseSettings = HttpClientSettings.defaults().withConnectTimeout(Duration.ofSeconds(10));
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, baseSettings);
		HttpClientSettings result = mapper.map(null);
		assertThat(result).isEqualTo(baseSettings);
	}

	@Test
	void mapMapsRedirects() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.setRedirects(HttpRedirects.DONT_FOLLOW);
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.redirects()).isEqualTo(HttpRedirects.DONT_FOLLOW);
	}

	@Test
	void mapMapsConnectTimeout() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.setConnectTimeout(Duration.ofSeconds(5));
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.connectTimeout()).isEqualTo(Duration.ofSeconds(5));
	}

	@Test
	void mapMapsReadTimeout() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.setReadTimeout(Duration.ofSeconds(30));
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.readTimeout()).isEqualTo(Duration.ofSeconds(30));
	}

	@Test
	void mapMapsCookieHandling() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.setCookieHandling(HttpCookieHandling.DISABLE);
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.cookieHandling()).isEqualTo(HttpCookieHandling.DISABLE);
	}

	@Test
	void mapMapsSslBundle() {
		SslBundle sslBundle = mock(SslBundle.class);
		SslBundles sslBundles = mock(SslBundles.class);
		given(sslBundles.getBundle("test-bundle")).willReturn(sslBundle);
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(sslBundles, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setBundle("test-bundle");
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isSameAs(sslBundle);
	}

	@Test
	void mapUsesBaseSettingsForMissingProperties() {
		HttpClientSettings baseSettings = new HttpClientSettings(null, HttpRedirects.FOLLOW_WHEN_POSSIBLE,
				Duration.ofSeconds(15), Duration.ofSeconds(25), null);
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, baseSettings);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.setConnectTimeout(Duration.ofSeconds(5));
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.redirects()).isEqualTo(HttpRedirects.FOLLOW_WHEN_POSSIBLE);
		assertThat(result.connectTimeout()).isEqualTo(Duration.ofSeconds(5));
		assertThat(result.readTimeout()).isEqualTo(Duration.ofSeconds(25));
	}

	@Test
	void mapWhenSslBundleRequestedButSslBundlesIsNullThrowsException() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setBundle("test-bundle");
		assertThatIllegalStateException().isThrownBy(() -> mapper.map(properties))
			.withMessage("No 'sslBundles' available");
	}

	@Test
	void mapWhenSslEnabledWithoutBundleUsesSystemDefault() throws Exception {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(true);
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isNotNull();
		assertThat(result.sslBundle().createSslContext()).isSameAs(SSLContext.getDefault());
	}

	@Test
	void mapWhenSslEnabledWithEmptyBundleUsesSystemDefault() throws Exception {
		SslBundles sslBundles = new DefaultSslBundleRegistry();
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(sslBundles, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(true);
		properties.getSsl().setBundle("");
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isNotNull();
		assertThat(result.sslBundle().createSslContext()).isSameAs(SSLContext.getDefault());
	}

	@Test
	void mapWhenSslEnabledWithBundleMapsSslBundle() {
		SslBundle sslBundle = mock(SslBundle.class);
		SslBundles sslBundles = mock(SslBundles.class);
		given(sslBundles.getBundle("test-bundle")).willReturn(sslBundle);
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(sslBundles, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(true);
		properties.getSsl().setBundle("test-bundle");
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isSameAs(sslBundle);
	}

	@Test
	void mapWhenSslDisabledWithBundleDoesNotUseBundle() {
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(false);
		properties.getSsl().setBundle("test-bundle");
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isNull();
	}

	@Test
	void mapWhenSslDisabledOverridesBaseSettingsSslBundle() {
		SslBundle baseSslBundle = mock(SslBundle.class);
		HttpClientSettings baseSettings = HttpClientSettings.ofSslBundle(baseSslBundle);
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, baseSettings);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setEnabled(false);
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isNull();
	}

	@Test
	void mapWhenSslNotConfiguredUsesBaseSettingsSslBundle() {
		SslBundle baseSslBundle = mock(SslBundle.class);
		HttpClientSettings baseSettings = HttpClientSettings.ofSslBundle(baseSslBundle);
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(null, baseSettings);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isSameAs(baseSslBundle);
	}

	@Test
	void mapWhenSslBundleIsEmptyStringTreatsBundleAsUnset() {
		SslBundles sslBundles = new DefaultSslBundleRegistry();
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(sslBundles, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setBundle("");
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isNull();
	}

	@Test
	void mapWhenSslBundleIsBlankTreatsBundleAsUnset() {
		SslBundles sslBundles = new DefaultSslBundleRegistry();
		HttpClientSettingsPropertyMapper mapper = new HttpClientSettingsPropertyMapper(sslBundles, null);
		TestHttpClientSettingsProperties properties = new TestHttpClientSettingsProperties();
		properties.getSsl().setBundle("   ");
		HttpClientSettings result = mapper.map(properties);
		assertThat(result.sslBundle()).isNull();
	}

	static class TestHttpClientSettingsProperties extends HttpClientSettingsProperties {

	}

}
