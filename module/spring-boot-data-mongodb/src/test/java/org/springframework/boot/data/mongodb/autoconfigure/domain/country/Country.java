/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.mongodb.autoconfigure.domain.country;

import java.io.Serializable;

import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Country implements Serializable {

	private static final long serialVersionUID = 1L;

	@SuppressWarnings("NullAway.Init")
	private String name;

	protected Country() {
	}

	public Country(String name) {
		this.name = name;
	}

	public String getName() {
		return this.name;
	}

	@Override
	public String toString() {
		return getName();
	}

}
