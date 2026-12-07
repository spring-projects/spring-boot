/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

/**
 * Exception thrown when an unrecognized option is encountered.
 *
 * @author Scott Frederick
 */
class UnknownOptionException extends RuntimeException {

	private final String optionName;

	UnknownOptionException(String optionName) {
		this.optionName = optionName;
	}

	@Override
	public String getMessage() {
		return "--" + this.optionName;
	}

}
