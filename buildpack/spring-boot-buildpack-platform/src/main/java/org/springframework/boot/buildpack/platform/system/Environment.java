/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.system;

import org.jspecify.annotations.Nullable;

/**
 * Provides access to environment variable values.
 *
 * @author Scott Frederick
 * @author Phillip Webb
 * @since 2.3.0
 */
@FunctionalInterface
public interface Environment {

	/**
	 * Standard {@link Environment} implementation backed by
	 * {@link System#getenv(String)}.
	 */
	Environment SYSTEM = System::getenv;

	/**
	 * Gets the value of the specified environment variable.
	 * @param name the name of the environment variable
	 * @return the string value of the variable, or {@code null} if the variable is not
	 * defined in the environment
	 */
	@Nullable String get(String name);

}
