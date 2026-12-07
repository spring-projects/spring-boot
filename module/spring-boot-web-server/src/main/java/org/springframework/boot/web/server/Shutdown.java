/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server;

/**
 * Configuration for shutting down a {@link WebServer}.
 *
 * @author Andy Wilkinson
 * @since 2.3.0
 */
public enum Shutdown {

	/**
	 * The {@link WebServer} should support graceful shutdown, allowing active requests
	 * time to complete.
	 */
	GRACEFUL,

	/**
	 * The {@link WebServer} should shut down immediately.
	 */
	IMMEDIATE

}
