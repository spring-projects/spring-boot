/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webclient;

import org.springframework.web.reactive.function.client.WebClient;

/**
 * Callback interface that can be used to customize a
 * {@link org.springframework.web.reactive.function.client.WebClient.Builder
 * WebClient.Builder}.
 *
 * @author Brian Clozel
 * @since 4.0.0
 */
@FunctionalInterface
public interface WebClientCustomizer {

	/**
	 * Callback to customize a
	 * {@link org.springframework.web.reactive.function.client.WebClient.Builder
	 * WebClient.Builder} instance.
	 * @param webClientBuilder the client builder to customize
	 */
	void customize(WebClient.Builder webClientBuilder);

}
