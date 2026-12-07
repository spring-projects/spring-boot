/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.properties.bind;

import org.jspecify.annotations.Nullable;

/**
 * Java bean with an additional public single-arg constructor.
 *
 * @author Phillip Webb
 */
public class JavaBeanWithPublicConstructor {

	private @Nullable String value;

	public JavaBeanWithPublicConstructor() {
	}

	public JavaBeanWithPublicConstructor(String value) {
		setValue(value);
	}

	public @Nullable String getValue() {
		return this.value;
	}

	public void setValue(@Nullable String value) {
		this.value = value;
	}

}
