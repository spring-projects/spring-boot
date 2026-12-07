/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.restart;

import java.net.URL;

/**
 * Simple mock {@link RestartInitializer} that returns an empty array of URLs.
 *
 * @author Phillip Webb
 */
public class MockRestartInitializer implements RestartInitializer {

	@Override
	public URL[] getInitialUrls(Thread thread) {
		return new URL[] {};
	}

}
