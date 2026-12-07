/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.quartz.autoconfigure;

/**
 * Define the supported Quartz {@code JobStore}.
 *
 * @author Stephane Nicoll
 * @since 4.0.0
 */
public enum JobStoreType {

	/**
	 * Store jobs in memory.
	 */
	MEMORY,

	/**
	 * Store jobs in the database.
	 */
	JDBC

}
