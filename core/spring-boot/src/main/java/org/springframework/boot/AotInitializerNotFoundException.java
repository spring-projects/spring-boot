/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot;

/**
 * Exception thrown when the AOT initializer couldn't be found.
 *
 * @author Moritz Halbritter
 * @since 3.2.6
 */
public class AotInitializerNotFoundException extends RuntimeException {

	private final Class<?> mainClass;

	public AotInitializerNotFoundException(Class<?> mainClass, String initializerClassName) {
		super("Startup with AOT mode enabled failed: AOT initializer %s could not be found"
			.formatted(initializerClassName));
		this.mainClass = mainClass;
	}

	public Class<?> getMainClass() {
		return this.mainClass;
	}

}
