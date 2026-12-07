/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.autoconfigure.jsontest.app;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

/**
 * Example object to read/write as JSON.
 *
 * @author Phillip Webb
 */
public class ExampleBasicObject {

	private @Nullable String value;

	public @Nullable String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj != null && obj.getClass() == getClass()) {
			return Objects.equals(this.value, ((ExampleBasicObject) obj).value);
		}
		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(this.value);
	}

}
