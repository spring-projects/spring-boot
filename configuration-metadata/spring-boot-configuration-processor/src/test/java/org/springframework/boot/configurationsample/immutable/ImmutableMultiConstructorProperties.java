/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.immutable;

import org.springframework.boot.configurationsample.TestConstructorBinding;

/**
 * Simple immutable properties with several constructors.
 *
 * @author Stephane Nicoll
 */
@SuppressWarnings("unused")
public class ImmutableMultiConstructorProperties {

	private final String name;

	/**
	 * Test description.
	 */
	private final String description;

	public ImmutableMultiConstructorProperties(String name) {
		this(name, null);
	}

	@TestConstructorBinding
	public ImmutableMultiConstructorProperties(String name, String description) {
		this.name = name;
		this.description = description;
	}

}
