/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.zipkin.autoconfigure;

import java.net.http.HttpClient.Builder;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link Builder HttpClient.Builder} used to send spans to Zipkin.
 *
 * @author Moritz Halbritter
 * @since 4.0.0
 */
@FunctionalInterface
public interface ZipkinHttpClientBuilderCustomizer {

	/**
	 * Customize the http client builder.
	 * @param httpClient the http client builder to customize
	 */
	void customize(Builder httpClient);

}
