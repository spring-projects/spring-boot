/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.converter.autoconfigure;

import java.util.Collection;

import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverters.ServerBuilder;
import org.springframework.http.converter.json.KotlinSerializationJsonHttpMessageConverter;

class DefaultServerHttpMessageConvertersCustomizer implements ServerHttpMessageConvertersCustomizer {

	private final Collection<HttpMessageConverter<?>> converters;

	DefaultServerHttpMessageConvertersCustomizer(Collection<HttpMessageConverter<?>> converters) {
		this.converters = converters;
	}

	@Override
	public void customize(ServerBuilder builder) {
		builder.registerDefaults();
		this.converters.forEach((converter) -> {
			if (converter instanceof KotlinSerializationJsonHttpMessageConverter) {
				builder.withKotlinSerializationJsonConverter(converter);
			}
			else {
				builder.addCustomConverter(converter);
			}
		});
	}

}
