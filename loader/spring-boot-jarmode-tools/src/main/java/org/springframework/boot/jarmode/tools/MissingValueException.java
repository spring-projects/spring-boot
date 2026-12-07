/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

/**
 * Exception thrown when a required value is not provided for an option.
 *
 * @author Scott Frederick
 */
class MissingValueException extends RuntimeException {

	private final String optionName;

	MissingValueException(String optionName) {
		this.optionName = optionName;
	}

	@Override
	public String getMessage() {
		return "--" + this.optionName;
	}

}
