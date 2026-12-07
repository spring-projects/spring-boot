/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.simple;

import org.springframework.boot.configurationsample.TestAutowired;

/**
 * Properties with autowired constructor.
 *
 * @author Madhura Bhave
 */
public class AutowiredProperties {

	/**
	 * The name of this simple properties.
	 */
	private String theName;

	@TestAutowired
	public AutowiredProperties(String theName) {
		this.theName = theName;
	}

	public String getTheName() {
		return this.theName;
	}

	public void setTheName(String name) {
		this.theName = name;
	}

}
