/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.ProxySelector;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Version;
import java.time.Duration;
import java.util.concurrent.Executor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link JdkClientHttpRequestFactoryBuilder} and {@link JdkHttpClientBuilder}.
 *
 * @author Phillip Webb
 */
class JdkClientHttpRequestFactoryBuilderTests
		extends AbstractClientHttpRequestFactoryBuilderTests<JdkClientHttpRequestFactory> {

	JdkClientHttpRequestFactoryBuilderTests() {
		super(JdkClientHttpRequestFactory.class, ClientHttpRequestFactoryBuilder.jdk());
	}

	@Test
	void withCustomizers() {
		TestCustomizer<HttpClient.Builder> httpClientCustomizer1 = new TestCustomizer<>();
		TestCustomizer<HttpClient.Builder> httpClientCustomizer2 = new TestCustomizer<>();
		ClientHttpRequestFactoryBuilder.jdk()
			.withHttpClientCustomizer(httpClientCustomizer1)
			.withHttpClientCustomizer(httpClientCustomizer2)
			.build();
		httpClientCustomizer1.assertCalled();
		httpClientCustomizer2.assertCalled();
	}

	@Test
	void withExecutor() {
		Executor executor = new SimpleAsyncTaskExecutor();
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk().withExecutor(executor).build();
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		assertThat(httpClient.executor()).containsSame(executor);
	}

	@Test
	void with() {
		TestCustomizer<HttpClient.Builder> customizer = new TestCustomizer<>();
		ClientHttpRequestFactoryBuilder.jdk().with((builder) -> builder.withHttpClientCustomizer(customizer)).build();
		customizer.assertCalled();
	}

	@Test
	void withProxySelector() {
		ProxySelector proxySelector = mock();
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
			.withProxySelector(proxySelector)
			.build();
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		assertThat(httpClient.proxy()).contains(proxySelector);
	}

	@Test
	void withProxySelectorWhenHasInetAddressMatcher() {
		ProxySelector proxySelector = mock();
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
			.withProxySelector(proxySelector)
			.build(HttpClientSettings.defaults().withInetAddressFilter(InetAddressFilter.externalAddresses()));
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		ProxySelector actual = httpClient.proxy().get();
		assertThat(actual).matches((proxy) -> proxy.getClass().getName().contains("JdkFiltered"));
		assertThat(actual).extracting("delegate").isEqualTo(proxySelector);
	}

	@Test
	void withChainedHttpClientCustomizerWhenHasInetAddressFilter() {
		ProxySelector proxySelector = mock();
		CookieHandler cookieHandler = mock();
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
			.withHttpClientCustomizer(
					(builder) -> builder.version(Version.HTTP_1_1).proxy(proxySelector).cookieHandler(cookieHandler))
			.build(HttpClientSettings.defaults().withInetAddressFilter(InetAddressFilter.externalAddresses()));
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		assertThat(httpClient.proxy().get()).isInstanceOf(JdkFilteredProxySelector.class)
			.extracting("delegate")
			.isSameAs(proxySelector);
		assertThat(httpClient.cookieHandler().get()).isInstanceOf(JdkFilteredCookieHandler.class)
			.extracting("delegate")
			.isSameAs(cookieHandler);
	}

	@Test
	void withHttpClientCustomizerThrowingExceptionWhenHasInetAddressFilterUnwrapsException() {
		assertThatIllegalArgumentException().isThrownBy(() -> ClientHttpRequestFactoryBuilder.jdk()
			.withHttpClientCustomizer((builder) -> builder.priority(0))
			.build(HttpClientSettings.defaults().withInetAddressFilter(InetAddressFilter.externalAddresses())));
	}

	@Test
	void defaultCookieHandlingWithInetAddressFilterDoesNotUseDefaultCookieHandler() {
		CookieHandler previous = CookieHandler.getDefault();
		CookieHandler.setDefault(new CookieManager());
		try {
			JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
				.build(HttpClientSettings.defaults().withInetAddressFilter(InetAddressFilter.externalAddresses()));
			HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
			assertThat(httpClient).isNotNull();
			assertThat(httpClient.cookieHandler().get()).isInstanceOf(JdkFilteredCookieHandler.class)
				.extracting("delegate")
				.isNull();
		}
		finally {
			CookieHandler.setDefault(previous);
		}
	}

	@Test
	void cookieHandlingDisabledWithInetAddressFilterDoesNotUseDefaultCookieHandler() {
		CookieHandler previous = CookieHandler.getDefault();
		CookieHandler.setDefault(new CookieManager());
		try {
			JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
				.build(HttpClientSettings.defaults()
					.withCookieHandling(HttpCookieHandling.DISABLE)
					.withInetAddressFilter(InetAddressFilter.externalAddresses()));
			HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
			assertThat(httpClient).isNotNull();
			assertThat(httpClient.cookieHandler().get()).isInstanceOf(JdkFilteredCookieHandler.class)
				.extracting("delegate")
				.isNull();
		}
		finally {
			CookieHandler.setDefault(previous);
		}
	}

	@Test
	void defaultCookieHandling() {
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
			.build(HttpClientSettings.defaults());
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		assertThat(httpClient.cookieHandler()).isEmpty();
	}

	@Test
	void cookieHandlingDisabled() {
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
			.build(HttpClientSettings.defaults().withCookieHandling(HttpCookieHandling.DISABLE));
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		assertThat(httpClient.cookieHandler()).isEmpty();
	}

	@ParameterizedTest
	@EnumSource(names = { "ENABLE", "ENABLE_WHEN_POSSIBLE" })
	void cookieHandlingEnabled(HttpCookieHandling cookieHandling) {
		JdkClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jdk()
			.build(HttpClientSettings.defaults().withCookieHandling(cookieHandling));
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(factory, "httpClient");
		assertThat(httpClient).isNotNull();
		assertThat(httpClient.cookieHandler()).isNotEmpty();
	}

	@Override
	protected long connectTimeout(JdkClientHttpRequestFactory requestFactory) {
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(requestFactory, "httpClient");
		assertThat(httpClient).isNotNull();
		return httpClient.connectTimeout().get().toMillis();
	}

	@Override
	protected long readTimeout(JdkClientHttpRequestFactory requestFactory) {
		Duration readTimeout = (Duration) ReflectionTestUtils.getField(requestFactory, "readTimeout");
		assertThat(readTimeout).isNotNull();
		return readTimeout.toMillis();
	}

}
