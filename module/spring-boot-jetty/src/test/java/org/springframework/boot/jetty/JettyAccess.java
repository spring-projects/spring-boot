/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jetty;

/**
 * Helper class to provide public access to package-private methods for testing purposes.
 *
 * @author Andy Wilkinson
 */
public final class JettyAccess {

	private JettyAccess() {

	}

	public static String getStartedLogMessage(JettyWebServer jettyWebServer) {
		return jettyWebServer.getStartedLogMessage();
	}

}
