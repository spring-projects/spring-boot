/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import org.springframework.boot.ssl.SslBundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link HttpClientSettings}.
 *
 * @author Phillip Webb
 */
class HttpClientSettingsTests {

	private static final Duration ONE_SECOND = Duration.ofSeconds(1);

	private static final Duration TWO_SECONDS = Duration.ofSeconds(2);

	@Test
	void defaults() {
		HttpClientSettings settings = HttpClientSettings.defaults();
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void createWithNulls() {
		HttpClientSettings settings = new HttpClientSettings(null, null, null, null, null, null);
		assertThat(settings.cookieHandling()).isNull();
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void createWithNullsWhenSpringBoot41() {
		HttpClientSettings settings = new HttpClientSettings(null, null, null, null, null);
		assertThat(settings.cookieHandling()).isNull();
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void withConnectTimeoutReturnsInstanceWithUpdatedConnectionTimeout() {
		HttpClientSettings settings = HttpClientSettings.defaults().withConnectTimeout(ONE_SECOND);
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isEqualTo(ONE_SECOND);
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void withReadTimeoutReturnsInstanceWithUpdatedReadTimeout() {
		HttpClientSettings settings = HttpClientSettings.defaults().withReadTimeout(ONE_SECOND);
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isEqualTo(ONE_SECOND);
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void withSslBundleReturnsInstanceWithUpdatedSslBundle() {
		SslBundle sslBundle = mock(SslBundle.class);
		HttpClientSettings settings = HttpClientSettings.defaults().withSslBundle(sslBundle);
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isSameAs(sslBundle);
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void withCookieHandlingReturnsInstanceWithUpdatedCookieHandling() {
		HttpClientSettings settings = HttpClientSettings.defaults().withCookieHandling(HttpCookieHandling.DISABLE);
		assertThat(settings.cookieHandling()).isEqualTo(HttpCookieHandling.DISABLE);
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void withRedirectsReturnsInstanceWithUpdatedRedirect() {
		HttpClientSettings settings = HttpClientSettings.defaults().withRedirects(HttpRedirects.DONT_FOLLOW);
		assertThat(settings.redirects()).isEqualTo(HttpRedirects.DONT_FOLLOW);
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isNull();
	}

	@Test
	void withInetAddressMatcherReturnsInstanceWithUpdatedInetAddressMatcher() {
		InetAddressFilter inetAddressMatcher = mock();
		HttpClientSettings settings = HttpClientSettings.defaults().withInetAddressFilter(inetAddressMatcher);
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isNull();
		assertThat(settings.inetAddressFilter()).isEqualTo(inetAddressMatcher);
	}

	@Test
	void orElseReturnsNewInstanceWithUpdatedValues() {
		SslBundle sslBundle = mock();
		InetAddressFilter inetAddressMatcher = mock();
		HttpClientSettings settings = new HttpClientSettings(null, null, ONE_SECOND, null, null, null)
			.orElse(new HttpClientSettings(HttpCookieHandling.ENABLE, HttpRedirects.FOLLOW_WHEN_POSSIBLE, TWO_SECONDS,
					TWO_SECONDS, sslBundle, inetAddressMatcher));
		assertThat(settings.cookieHandling()).isEqualTo(HttpCookieHandling.ENABLE);
		assertThat(settings.redirects()).isEqualTo(HttpRedirects.FOLLOW_WHEN_POSSIBLE);
		assertThat(settings.connectTimeout()).isEqualTo(ONE_SECOND);
		assertThat(settings.readTimeout()).isEqualTo(TWO_SECONDS);
		assertThat(settings.sslBundle()).isEqualTo(sslBundle);
		assertThat(settings.inetAddressFilter()).isEqualTo(inetAddressMatcher);
	}

	@Test
	void ofSslBundleCreatesNewSettings() {
		SslBundle sslBundle = mock(SslBundle.class);
		HttpClientSettings settings = HttpClientSettings.ofSslBundle(sslBundle);
		assertThat(settings.redirects()).isNull();
		assertThat(settings.connectTimeout()).isNull();
		assertThat(settings.readTimeout()).isNull();
		assertThat(settings.sslBundle()).isSameAs(sslBundle);
		assertThat(settings.inetAddressFilter()).isNull();
	}

}
