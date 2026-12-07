/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.preinitialize;

import java.time.ZoneId;

/**
 * {@link BackgroundPreinitializer} for {@link ZoneId}.
 *
 * @author Phillip Webb
 */
final class ZoneIdBackgroundPreinitializer implements BackgroundPreinitializer {

	@Override
	public void preinitialize() throws Exception {
		ZoneId.systemDefault();
	}

}
