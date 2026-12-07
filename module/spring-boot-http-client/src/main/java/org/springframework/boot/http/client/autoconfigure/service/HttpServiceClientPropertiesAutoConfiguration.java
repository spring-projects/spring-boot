/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure.service;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * {@link EnableAutoConfiguration Auto-configuration} for
 * {@link HttpServiceClientProperties}.
 *
 * @author Phillip Webb
 * @since 4.0.2
 */
@AutoConfiguration
public final class HttpServiceClientPropertiesAutoConfiguration {

	@Bean
	HttpServiceClientProperties httpServiceClientProperties(Environment environment) {
		return HttpServiceClientProperties.bind(environment);
	}

}
