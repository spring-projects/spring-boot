/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.testing.springbootapplications.jsontests;

class VehicleDetails {

	private final String make;

	private final String model;

	VehicleDetails(String make, String model) {
		this.make = make;
		this.model = model;
	}

	String getMake() {
		return this.make;
	}

	String getModel() {
		return this.model;
	}

}
