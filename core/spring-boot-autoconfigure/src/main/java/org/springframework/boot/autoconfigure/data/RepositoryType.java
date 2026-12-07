/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.data;

/**
 * Type of Spring Data repositories to enable.
 *
 * @author Andy Wilkinson
 * @since 2.0.0
 */
public enum RepositoryType {

	/**
	 * Enables all repository types automatically based on their availability.
	 */
	AUTO,

	/**
	 * Enables imperative repositories.
	 */
	IMPERATIVE,

	/**
	 * Enables no repositories.
	 */
	NONE,

	/**
	 * Enables reactive repositories.
	 */
	REACTIVE

}
