/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.restclient.autoconfigure;

import java.time.Duration;
import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.HttpRedirects;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.Builder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link AutoConfiguredRestClientSsl}.
 *
 * @author Dmytro Nosan
 * @author Phillip Webb
 */
class AutoConfiguredRestClientSslTests {

	private final HttpClientSettings settings = HttpClientSettings
		.ofSslBundle(mock(SslBundle.class, "Default SslBundle"))
		.withRedirects(HttpRedirects.DONT_FOLLOW)
		.withReadTimeout(Duration.ofSeconds(10))
		.withConnectTimeout(Duration.ofSeconds(30));

	@Mock
	private SslBundles sslBundles;

	@Mock
	private ClientHttpRequestFactoryBuilder<ClientHttpRequestFactory> factoryBuilder;

	@Mock
	private ClientHttpRequestFactory factory;

	private AutoConfiguredRestClientSsl restClientSsl;

	@BeforeEach
	void setup() {
		MockitoAnnotations.openMocks(this);
		this.restClientSsl = new AutoConfiguredRestClientSsl(this.factoryBuilder, this.settings, this.sslBundles);
	}

	@Test
	void shouldConfigureRestClientUsingBundleName() {
		String bundleName = "test";
		SslBundle sslBundle = mock(SslBundle.class, "SslBundle named '%s'".formatted(bundleName));
		given(this.sslBundles.getBundle(bundleName)).willReturn(sslBundle);
		given(this.factoryBuilder.build(this.settings.withSslBundle(sslBundle))).willReturn(this.factory);
		RestClient restClient = build(this.restClientSsl.fromBundle(bundleName));
		assertThat(restClient).hasFieldOrPropertyWithValue("clientRequestFactory", this.factory);
	}

	@Test
	void shouldConfigureRestClientUsingBundle() {
		SslBundle sslBundle = mock(SslBundle.class, "Custom SslBundle");
		given(this.factoryBuilder.build(this.settings.withSslBundle(sslBundle))).willReturn(this.factory);
		RestClient restClient = build(this.restClientSsl.fromBundle(sslBundle));
		assertThat(restClient).hasFieldOrPropertyWithValue("clientRequestFactory", this.factory);
	}

	private RestClient build(Consumer<RestClient.Builder> customizer) {
		Builder builder = RestClient.builder();
		customizer.accept(builder);
		return builder.build();
	}

}
