/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.preinitialize;

import org.springframework.core.convert.ConversionService;
import org.springframework.format.support.DefaultFormattingConversionService;

/**
 * {@link BackgroundPreinitializer} for Spring's {@link ConversionService}.
 *
 * @author Phillip Webb
 */
final class ConversionServiceBackgroundPreinitializer implements BackgroundPreinitializer {

	@Override
	public void preinitialize() throws Exception {
		new DefaultFormattingConversionService();
	}

}
