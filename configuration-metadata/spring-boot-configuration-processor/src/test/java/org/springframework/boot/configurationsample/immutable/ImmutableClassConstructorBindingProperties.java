/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.immutable;

/**
 * Simple immutable properties with several constructors.
 *
 * @author Stephane Nicoll
 */
@SuppressWarnings("unused")
public class ImmutableClassConstructorBindingProperties {

	private final String name;

	private final String description;

	public ImmutableClassConstructorBindingProperties(String name, String description) {
		this.name = name;
		this.description = description;
	}

}
