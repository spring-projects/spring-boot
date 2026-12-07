/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint;

import org.jspecify.annotations.Nullable;

/**
 * Indicate that an endpoint request is invalid.
 *
 * @author Stephane Nicoll
 * @since 2.0.0
 */
public class InvalidEndpointRequestException extends RuntimeException {

	private final @Nullable String reason;

	public InvalidEndpointRequestException(String message, @Nullable String reason) {
		super(message);
		this.reason = reason;
	}

	public InvalidEndpointRequestException(String message, @Nullable String reason, @Nullable Throwable cause) {
		super(message, cause);
		this.reason = reason;
	}

	/**
	 * Return the reason explaining why the request is invalid, potentially {@code null}.
	 * @return the reason for the failure
	 */
	public @Nullable String getReason() {
		return this.reason;
	}

}
