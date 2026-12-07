/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.sql.init;

/**
 * Supported database initialization modes.
 *
 * @author Andy Wilkinson
 * @since 2.5.1
 * @see AbstractScriptDatabaseInitializer
 */
public enum DatabaseInitializationMode {

	/**
	 * Always initialize the database.
	 */
	ALWAYS,

	/**
	 * Only initialize an embedded database.
	 */
	EMBEDDED,

	/**
	 * Never initialize the database.
	 */
	NEVER

}
