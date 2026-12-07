/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import io.netty.channel.ChannelOption;
import org.junit.jupiter.api.Test;
import reactor.netty.http.client.HttpClient;

import org.springframework.http.client.ReactorClientHttpRequestFactory;
import org.springframework.http.client.ReactorResourceFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.spy;

/**
 * Tests for {@link ReactorClientHttpRequestFactoryBuilder} and
 * {@link ReactorHttpClientBuilder}.
 *
 * @author Phillip Webb
 * @author Andy Wilkinson
 */
class ReactorClientHttpRequestFactoryBuilderTests
		extends AbstractClientHttpRequestFactoryBuilderTests<ReactorClientHttpRequestFactory> {

	ReactorClientHttpRequestFactoryBuilderTests() {
		super(ReactorClientHttpRequestFactory.class, ClientHttpRequestFactoryBuilder.reactor());
	}

	@Test
	void withHttpClientFactory() {
		boolean[] called = new boolean[1];
		Supplier<HttpClient> httpClientFactory = () -> {
			called[0] = true;
			return HttpClient.create();
		};
		ClientHttpRequestFactoryBuilder.reactor().withHttpClientFactory(httpClientFactory).build();
		assertThat(called).containsExactly(true);
	}

	@Test
	void withReactorResourceFactory() {
		ReactorResourceFactory resourceFactory = spy(new ReactorResourceFactory());
		ClientHttpRequestFactoryBuilder.reactor().withReactorResourceFactory(resourceFactory).build();
		then(resourceFactory).should().getConnectionProvider();
		then(resourceFactory).should().getLoopResources();
	}

	@Test
	void withCustomizers() {
		List<HttpClient> httpClients = new ArrayList<>();
		UnaryOperator<HttpClient> httpClientCustomizer1 = (httpClient) -> {
			httpClients.add(httpClient);
			return httpClient;
		};
		UnaryOperator<HttpClient> httpClientCustomizer2 = (httpClient) -> {
			httpClients.add(httpClient);
			return httpClient;
		};
		ClientHttpRequestFactoryBuilder.reactor()
			.withHttpClientCustomizer(httpClientCustomizer1)
			.withHttpClientCustomizer(httpClientCustomizer2)
			.build();
		assertThat(httpClients).hasSize(2);
	}

	@Test
	void with() {
		boolean[] called = new boolean[1];
		Supplier<HttpClient> httpClientFactory = () -> {
			called[0] = true;
			return HttpClient.create();
		};
		ClientHttpRequestFactoryBuilder.reactor()
			.with((builder) -> builder.withHttpClientFactory(httpClientFactory))
			.build();
		assertThat(called).containsExactly(true);
	}

	@Override
	protected long connectTimeout(ReactorClientHttpRequestFactory requestFactory) {
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(requestFactory, "httpClient");
		assertThat(httpClient).isNotNull();
		Object connectTimeout = httpClient.configuration().options().get(ChannelOption.CONNECT_TIMEOUT_MILLIS);
		assertThat(connectTimeout).isNotNull();
		return (int) connectTimeout;
	}

	@Override
	protected long readTimeout(ReactorClientHttpRequestFactory requestFactory) {
		Duration readTimeout = (Duration) ReflectionTestUtils.getField(requestFactory, "readTimeout");
		assertThat(readTimeout).isNotNull();
		return readTimeout.toMillis();
	}

}
