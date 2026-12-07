/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.packaging.nativeimage.advanced.nestedconfigurationproperties;

public class Nested {

	private int number;

	// @fold:on // getters / setters...
	public int getNumber() {
		return this.number;
	}

	public void setNumber(int number) {
		this.number = number;
	}
	// @fold:off

}
