/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jetty;

import org.eclipse.jetty.server.Server;

import org.springframework.boot.jetty.servlet.JettyServletWebServerFactory;

/**
 * Callback interface that can be used to customize a Jetty {@link Server}.
 *
 * @author Dave Syer
 * @since 4.0.0
 * @see JettyServletWebServerFactory
 */
@FunctionalInterface
public interface JettyServerCustomizer {

	/**
	 * Customize the server.
	 * @param server the server to customize
	 */
	void customize(Server server);

}
