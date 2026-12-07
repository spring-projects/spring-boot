/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.actuator.endpoints.implementingcustom;

class CustomData {

	private final String name;

	private final int counter;

	CustomData(String name, int counter) {
		this.name = name;
		this.counter = counter;
	}

	String getName() {
		return this.name;
	}

	int getCounter() {
		return this.counter;
	}

}
