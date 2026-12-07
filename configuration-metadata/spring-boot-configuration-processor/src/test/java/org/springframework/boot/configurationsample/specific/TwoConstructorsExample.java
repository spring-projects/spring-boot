/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.specific;

/**
 * A type with more than one constructor.
 *
 * @author Stephane Nicoll
 */
public class TwoConstructorsExample {

	private String name;

	public TwoConstructorsExample() {
	}

	public TwoConstructorsExample(String name) {
		this.name = name;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
