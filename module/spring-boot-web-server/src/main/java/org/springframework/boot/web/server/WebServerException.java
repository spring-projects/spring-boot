/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server;

import org.jspecify.annotations.Nullable;

/**
 * Exceptions thrown by a web server.
 *
 * @author Phillip Webb
 * @since 2.0.0
 */
@SuppressWarnings("serial")
public class WebServerException extends RuntimeException {

	public WebServerException(String message, @Nullable Throwable cause) {
		super(message, cause);
	}

}
