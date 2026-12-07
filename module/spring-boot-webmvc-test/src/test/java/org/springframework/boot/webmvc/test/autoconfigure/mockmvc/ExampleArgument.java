/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

/**
 * @author Phillip Webb
 */
public class ExampleArgument {

	private final String value;

	public ExampleArgument(String value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return this.value;
	}

}
