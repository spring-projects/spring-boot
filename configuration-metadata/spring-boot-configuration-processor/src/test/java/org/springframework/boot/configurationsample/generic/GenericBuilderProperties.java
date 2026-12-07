/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.generic;

/**
 * A configuration properties that uses the builder pattern with a generic.
 *
 * @param <T> the type of the return type
 * @author Stephane Nicoll
 */
public class GenericBuilderProperties<T extends GenericBuilderProperties<T>> {

	private int number;

	public int getNumber() {
		return this.number;
	}

	@SuppressWarnings("unchecked")
	public T setNumber(int number) {
		this.number = number;
		return (T) this;
	}

}
