/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.resttestclient.autoconfigure;

import java.util.Collection;

import org.springframework.boot.http.converter.autoconfigure.ClientHttpMessageConvertersCustomizer;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * {@link RestTestClientBuilderCustomizer} for a typical Spring Boot application. Usually
 * applied automatically via
 * {@link AutoConfigureRestTestClient @AutoConfigureRestTestClient}, but may also be used
 * directly.
 *
 * @author Andy Wilkinson
 * @since 4.0.0
 */
public class SpringBootRestTestClientBuilderCustomizer implements RestTestClientBuilderCustomizer {

	private final Collection<ClientHttpMessageConvertersCustomizer> messageConverterCustomizers;

	/**
	 * Create a new {@code SpringBootRestTestClientBuilderCustomizer} that will configure
	 * the builder's message converters using the given
	 * {@code messageConverterCustomizers}.
	 * @param messageConverterCustomizers the message converter customizers
	 */
	public SpringBootRestTestClientBuilderCustomizer(
			Collection<ClientHttpMessageConvertersCustomizer> messageConverterCustomizers) {
		this.messageConverterCustomizers = messageConverterCustomizers;

	}

	@Override
	public void customize(RestTestClient.Builder<?> builder) {
		if (this.messageConverterCustomizers.isEmpty()) {
			return;
		}
		builder.configureMessageConverters((configurer) -> this.messageConverterCustomizers
			.forEach((customizer) -> customizer.customize(configurer)));
	}

}
