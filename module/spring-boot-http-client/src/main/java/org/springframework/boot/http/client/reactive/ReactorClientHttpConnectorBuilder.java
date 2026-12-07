/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.reactive;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import org.jspecify.annotations.Nullable;
import reactor.netty.http.client.HttpClient;

import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.ReactorHttpClientBuilder;
import org.springframework.http.client.ReactorResourceFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;

/**
 * Builder for {@link ClientHttpConnectorBuilder#reactor()}.
 *
 * @author Phillip Webb
 * @since 3.5.0
 */
public final class ReactorClientHttpConnectorBuilder
		extends AbstractClientHttpConnectorBuilder<ReactorClientHttpConnector> {

	private final ReactorHttpClientBuilder httpClientBuilder;

	ReactorClientHttpConnectorBuilder() {
		this(null, new ReactorHttpClientBuilder());
	}

	private ReactorClientHttpConnectorBuilder(@Nullable List<Consumer<ReactorClientHttpConnector>> customizers,
			ReactorHttpClientBuilder httpClientBuilder) {
		super(customizers);
		this.httpClientBuilder = httpClientBuilder;
	}

	@Override
	public ReactorClientHttpConnectorBuilder withCustomizer(Consumer<ReactorClientHttpConnector> customizer) {
		return new ReactorClientHttpConnectorBuilder(mergedCustomizers(customizer), this.httpClientBuilder);
	}

	@Override
	public ReactorClientHttpConnectorBuilder withCustomizers(
			Collection<Consumer<ReactorClientHttpConnector>> customizers) {
		return new ReactorClientHttpConnectorBuilder(mergedCustomizers(customizers), this.httpClientBuilder);
	}

	/**
	 * Return a new {@link ReactorClientHttpConnectorBuilder} that uses the given
	 * {@link ReactorResourceFactory} to create the underlying {@link HttpClient}.
	 * @param reactorResourceFactory the {@link ReactorResourceFactory} to use
	 * @return a new {@link ReactorClientHttpConnectorBuilder} instance
	 */
	public ReactorClientHttpConnectorBuilder withReactorResourceFactory(ReactorResourceFactory reactorResourceFactory) {
		Assert.notNull(reactorResourceFactory, "'reactorResourceFactory' must not be null");
		return new ReactorClientHttpConnectorBuilder(getCustomizers(),
				this.httpClientBuilder.withReactorResourceFactory(reactorResourceFactory));
	}

	/**
	 * Return a new {@link ReactorClientHttpConnectorBuilder} that uses the given factory
	 * to create the underlying {@link HttpClient}.
	 * @param factory the factory to use
	 * @return a new {@link ReactorClientHttpConnectorBuilder} instance
	 */
	public ReactorClientHttpConnectorBuilder withHttpClientFactory(Supplier<HttpClient> factory) {
		Assert.notNull(factory, "'factory' must not be null");
		return new ReactorClientHttpConnectorBuilder(getCustomizers(),
				this.httpClientBuilder.withHttpClientFactory(factory));
	}

	/**
	 * Return a new {@link ReactorClientHttpConnectorBuilder} that applies additional
	 * customization to the underlying {@link HttpClient}.
	 * @param httpClientCustomizer the customizer to apply
	 * @return a new {@link ReactorClientHttpConnectorBuilder} instance
	 */
	public ReactorClientHttpConnectorBuilder withHttpClientCustomizer(UnaryOperator<HttpClient> httpClientCustomizer) {
		Assert.notNull(httpClientCustomizer, "'httpClientCustomizer' must not be null");
		return new ReactorClientHttpConnectorBuilder(getCustomizers(),
				this.httpClientBuilder.withHttpClientCustomizer(httpClientCustomizer));
	}

	/**
	 * Return a new {@link ReactorClientHttpConnectorBuilder} that applies the given
	 * customizer. This can be useful for applying pre-packaged customizations.
	 * @param customizer the customizer to apply
	 * @return a new {@link ReactorClientHttpConnectorBuilder}
	 * @since 4.0.0
	 */
	public ReactorClientHttpConnectorBuilder with(UnaryOperator<ReactorClientHttpConnectorBuilder> customizer) {
		return customizer.apply(this);
	}

	@Override
	protected ReactorClientHttpConnector createClientHttpConnector(HttpClientSettings settings) {
		HttpClient httpClient = this.httpClientBuilder.build(settings);
		return new ReactorClientHttpConnector(httpClient);
	}

	static class Classes {

		static final String HTTP_CLIENT = "reactor.netty.http.client.HttpClient";

		static boolean present(@Nullable ClassLoader classLoader) {
			return ClassUtils.isPresent(HTTP_CLIENT, classLoader);
		}

	}

}
