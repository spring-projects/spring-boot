/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.properties;

import org.jspecify.annotations.Nullable;

/**
 * Class used to test multi-constructor binding. Must be public and have public
 * constructors.
 *
 * @author Phillip Webb
 */
public class MultiConstructorConfigurationProperties {

	private @Nullable String name;

	private int age;

	public MultiConstructorConfigurationProperties() {
	}

	public MultiConstructorConfigurationProperties(String name) {
		this.name = name;
	}

	public @Nullable String getName() {
		return this.name;
	}

	public void setName(@Nullable String name) {
		this.name = name;
	}

	public int getAge() {
		return this.age;
	}

	public void setAge(int age) {
		this.age = age;
	}

}
