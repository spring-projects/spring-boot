/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat;

import java.util.Map;

import org.apache.catalina.Service;
import org.apache.catalina.connector.Connector;

/**
 * Helper class to provide public access to package-private methods for testing purposes.
 *
 * @author Andy Wilkinson
 */
public final class TomcatAccess {

	private TomcatAccess() {

	}

	public static Map<Service, Connector[]> getServiceConnectors(TomcatWebServer tomcatWebServer) {
		return tomcatWebServer.getServiceConnectors();
	}

	public static String getStartedLogMessage(TomcatWebServer tomcatWebServer) {
		return tomcatWebServer.getStartedLogMessage();
	}

}
