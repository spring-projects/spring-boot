/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.rsocket.server;

import io.rsocket.core.RSocketServer;

/**
 * Callback interface that can be used to customize a {@link RSocketServer}.
 *
 * @author Brian Clozel
 * @since 2.3.0
 * @see RSocketServer
 */
@FunctionalInterface
public interface RSocketServerCustomizer {

	/**
	 * Callback to customize a {@link RSocketServer} instance.
	 * @param rSocketServer the RSocket server to customize
	 */
	void customize(RSocketServer rSocketServer);

}
