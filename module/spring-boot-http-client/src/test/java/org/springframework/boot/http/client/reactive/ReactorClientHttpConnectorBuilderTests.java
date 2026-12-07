/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.reactive;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import io.netty.channel.ChannelOption;
import org.junit.jupiter.api.Test;
import reactor.netty.http.client.HttpClient;

import org.springframework.boot.http.client.ReactorHttpClientBuilder;
import org.springframework.http.client.ReactorResourceFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.spy;

/**
 * Tests for {@link ReactorClientHttpConnectorBuilder} and
 * {@link ReactorHttpClientBuilder}.
 *
 * @author Phillip Webb
 */
class ReactorClientHttpConnectorBuilderTests
		extends AbstractClientHttpConnectorBuilderTests<ReactorClientHttpConnector> {

	ReactorClientHttpConnectorBuilderTests() {
		super(ReactorClientHttpConnector.class, ClientHttpConnectorBuilder.reactor());
	}

	@Test
	void withHttpClientFactory() {
		boolean[] called = new boolean[1];
		Supplier<HttpClient> httpClientFactory = () -> {
			called[0] = true;
			return HttpClient.create();
		};
		ClientHttpConnectorBuilder.reactor().withHttpClientFactory(httpClientFactory).build();
		assertThat(called).containsExactly(true);
	}

	@Test
	void withReactorResourceFactory() {
		ReactorResourceFactory resourceFactory = spy(new ReactorResourceFactory());
		ClientHttpConnectorBuilder.reactor().withReactorResourceFactory(resourceFactory).build();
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
		ClientHttpConnectorBuilder.reactor()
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
		ClientHttpConnectorBuilder.reactor()
			.with((builder) -> builder.withHttpClientFactory(httpClientFactory))
			.build();
		assertThat(called).containsExactly(true);
	}

	@Override
	protected long connectTimeout(ReactorClientHttpConnector connector) {
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(connector, "httpClient");
		assertThat(httpClient).isNotNull();
		Object connectTimeout = httpClient.configuration().options().get(ChannelOption.CONNECT_TIMEOUT_MILLIS);
		assertThat(connectTimeout).isNotNull();
		return (int) connectTimeout;
	}

	@Override
	protected long readTimeout(ReactorClientHttpConnector connector) {
		HttpClient httpClient = (HttpClient) ReflectionTestUtils.getField(connector, "httpClient");
		assertThat(httpClient).isNotNull();
		Duration responseTimeout = httpClient.configuration().responseTimeout();
		assertThat(responseTimeout).isNotNull();
		return (int) responseTimeout.toMillis();
	}

}
