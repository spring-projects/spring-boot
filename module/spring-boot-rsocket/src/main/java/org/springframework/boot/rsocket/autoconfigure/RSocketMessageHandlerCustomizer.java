/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.rsocket.autoconfigure;

import org.springframework.messaging.rsocket.annotation.support.RSocketMessageHandler;

/**
 * Callback interface that can be used to customize a {@link RSocketMessageHandler}.
 *
 * @author Aarti Gupta
 * @author Madhura Bhave
 * @since 4.0.0
 */
@FunctionalInterface
public interface RSocketMessageHandlerCustomizer {

	/**
	 * Customize the {@link RSocketMessageHandler}.
	 * @param messageHandler the message handler to customize
	 */
	void customize(RSocketMessageHandler messageHandler);

}
