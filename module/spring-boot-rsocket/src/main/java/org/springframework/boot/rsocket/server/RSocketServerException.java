/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.rsocket.server;

/**
 * Exceptions thrown by an RSocket server.
 *
 * @author Brian Clozel
 * @since 2.2.0
 */
public class RSocketServerException extends RuntimeException {

	public RSocketServerException(String message, Throwable cause) {
		super(message, cause);
	}

}
