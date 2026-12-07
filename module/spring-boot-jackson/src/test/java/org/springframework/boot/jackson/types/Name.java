/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.types;

import org.jspecify.annotations.Nullable;

/**
 * Sample object used for tests.
 *
 * @author Paul Aly
 */
public class Name {

	protected final @Nullable String name;

	public Name(@Nullable String name) {
		this.name = name;
	}

	public @Nullable String getName() {
		return this.name;
	}

}
