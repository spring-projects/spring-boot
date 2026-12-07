/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.preinitialize;

import java.nio.charset.StandardCharsets;

/**
 * {@link BackgroundPreinitializer} for commonly used charsets.
 *
 * @author Phillip Webb
 */
final class CharsetsBackgroundPreinitializer implements BackgroundPreinitializer {

	@Override
	public void preinitialize() throws Exception {
		StandardCharsets.UTF_8.name();
	}

}
