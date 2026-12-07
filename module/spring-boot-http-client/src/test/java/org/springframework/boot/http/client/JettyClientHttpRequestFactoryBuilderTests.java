/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.HttpClientTransport;
import org.eclipse.jetty.client.transport.HttpClientTransportOverHTTP;
import org.eclipse.jetty.http.HttpCookieStore;
import org.eclipse.jetty.io.ClientConnector;
import org.eclipse.jetty.util.SocketAddressResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import org.springframework.http.client.JettyClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link JettyClientHttpRequestFactoryBuilder} and
 * {@link JettyHttpClientBuilder}.
 *
 * @author Phillip Webb
 */
class JettyClientHttpRequestFactoryBuilderTests
		extends AbstractClientHttpRequestFactoryBuilderTests<JettyClientHttpRequestFactory> {

	JettyClientHttpRequestFactoryBuilderTests() {
		super(JettyClientHttpRequestFactory.class, ClientHttpRequestFactoryBuilder.jetty());
	}

	@Test
	void withCustomizers() {
		TestCustomizer<HttpClient> httpClientCustomizer1 = new TestCustomizer<>();
		TestCustomizer<HttpClient> httpClientCustomizer2 = new TestCustomizer<>();
		TestCustomizer<HttpClientTransport> httpClientTransportCustomizer = new TestCustomizer<>();
		TestCustomizer<ClientConnector> clientConnectorCustomizerCustomizer = new TestCustomizer<>();
		ClientHttpRequestFactoryBuilder.jetty()
			.withHttpClientCustomizer(httpClientCustomizer1)
			.withHttpClientCustomizer(httpClientCustomizer2)
			.withHttpClientTransportCustomizer(httpClientTransportCustomizer)
			.withClientConnectorCustomizerCustomizer(clientConnectorCustomizerCustomizer)
			.build();
		httpClientCustomizer1.assertCalled();
		httpClientCustomizer2.assertCalled();
		httpClientTransportCustomizer.assertCalled();
		clientConnectorCustomizerCustomizer.assertCalled();
	}

	@Test
	void with() {
		TestCustomizer<HttpClient> customizer = new TestCustomizer<>();
		ClientHttpRequestFactoryBuilder.jetty().with((builder) -> builder.withHttpClientCustomizer(customizer)).build();
		customizer.assertCalled();
	}

	@Test
	void withHttpClientTransportFactory() {
		JettyClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jetty()
			.withHttpClientTransportFactory(TestHttpClientTransport::new)
			.build();
		assertThat(factory).extracting("httpClient")
			.extracting("transport")
			.isInstanceOf(TestHttpClientTransport.class);
	}

	@Test
	void withSocketAddressResolver() {
		SocketAddressResolver socketAddressResolver = mock();
		JettyClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jetty()
			.withSocketAddressResolver(socketAddressResolver)
			.build();
		assertThat(factory).extracting("httpClient.resolver").isSameAs(socketAddressResolver);
	}

	@Test
	void withSocketAddressResolverWhenHasInetAddressMatcher() {
		SocketAddressResolver socketAddressResolver = mock();
		JettyClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jetty()
			.withSocketAddressResolver(socketAddressResolver)
			.build(HttpClientSettings.defaults().withInetAddressFilter(InetAddressFilter.externalAddresses()));
		assertThat(factory).extracting("httpClient.resolver")
			.matches((resolver) -> resolver.getClass().getName().contains("JettyFiltered"));
		assertThat(factory).extracting("httpClient.resolver.delegate").isSameAs(socketAddressResolver);
	}

	@Test
	void defaultCookieHandling() {
		JettyClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jetty()
			.build(HttpClientSettings.defaults());
		assertThat(factory).extracting("httpClient.cookieStore").isNull();
	}

	@Test
	void cookieHandlingDisabled() {
		JettyClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jetty()
			.build(HttpClientSettings.defaults().withCookieHandling(HttpCookieHandling.DISABLE));
		assertThat(factory).extracting("httpClient.cookieStore").isInstanceOf(HttpCookieStore.Empty.class);
	}

	@ParameterizedTest
	@EnumSource(names = { "ENABLE", "ENABLE_WHEN_POSSIBLE" })
	void cookieHandlingEnabled(HttpCookieHandling cookieHandling) {
		JettyClientHttpRequestFactory factory = ClientHttpRequestFactoryBuilder.jetty()
			.build(HttpClientSettings.defaults().withCookieHandling(cookieHandling));
		assertThat(factory).extracting("httpClient.cookieStore").isInstanceOf(HttpCookieStore.Default.class);
	}

	@Override
	protected long connectTimeout(JettyClientHttpRequestFactory requestFactory) {
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(requestFactory, "httpClient");
		assertThat(httpClient).isNotNull();
		return httpClient.getConnectTimeout();
	}

	@Override
	protected long readTimeout(JettyClientHttpRequestFactory requestFactory) {
		Object field = ReflectionTestUtils.getField(requestFactory, "readTimeout");
		assertThat(field).isNotNull();
		return (long) field;
	}

	static class TestHttpClientTransport extends HttpClientTransportOverHTTP {

		TestHttpClientTransport(ClientConnector connector) {
			super(connector);
		}

	}

}
