/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.converter.autoconfigure;

import org.springframework.boot.autoconfigure.preinitialize.BackgroundPreinitializer;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.support.AllEncompassingFormHttpMessageConverter;

/**
 * {@link BackgroundPreinitializer} Spring's {@link HttpMessageConverter} implementations.
 *
 * @author Phillip Webb
 */
final class MessageConverterBackgroundPreinitializer implements BackgroundPreinitializer {

	@Override
	public void preinitialize() throws Exception {
		new AllEncompassingFormHttpMessageConverter();
	}

}
