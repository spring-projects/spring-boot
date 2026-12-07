/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.restclient;

import org.springframework.web.client.RestClient;

/**
 * Callback interface that can be used to customize a
 * {@link org.springframework.web.client.RestClient.Builder RestClient.Builder}.
 *
 * @author Arjen Poutsma
 * @since 4.0.0
 */
@FunctionalInterface
public interface RestClientCustomizer {

	/**
	 * Callback to customize a {@link org.springframework.web.client.RestClient.Builder
	 * RestClient.Builder} instance.
	 * @param restClientBuilder the client builder to customize
	 */
	void customize(RestClient.Builder restClientBuilder);

}
