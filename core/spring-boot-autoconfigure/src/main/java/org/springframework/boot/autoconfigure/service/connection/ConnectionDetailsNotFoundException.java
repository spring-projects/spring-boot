/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.service.connection;

/**
 * {@link RuntimeException} thrown when required {@link ConnectionDetails} could not be
 * found.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @since 3.1.0
 */
public class ConnectionDetailsNotFoundException extends RuntimeException {

	<S> ConnectionDetailsNotFoundException(S source) {
		this("No ConnectionDetails found for source '%s'".formatted(source));
	}

	public ConnectionDetailsNotFoundException(String message) {
		super(message);
	}

	public ConnectionDetailsNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}

}
