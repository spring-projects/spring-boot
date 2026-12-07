/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.simple;

/**
 * Grandparent for {@link HierarchicalProperties}.
 *
 * @author Stephane Nicoll
 */
public abstract class HierarchicalPropertiesGrandparent {

	/**
	 * Grandparent property.
	 */
	private String first = "one";

	public String getFirst() {
		return this.first;
	}

	public void setFirst(String first) {
		this.first = first;
	}

}
