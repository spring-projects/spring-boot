/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jdbc;

/**
 * An enumeration of the available schema management options.
 *
 * @author Stephane Nicoll
 * @since 2.0.0
 */
public enum SchemaManagement {

	/**
	 * The schema is managed and will be created at the appropriate time.
	 */
	MANAGED,

	/**
	 * The schema is not managed.
	 */
	UNMANAGED

}
