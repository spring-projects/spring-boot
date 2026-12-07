/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure;

/**
 * MVC print options specified from {@link AutoConfigureMockMvc @AutoConfigureMockMvc}.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
public enum MockMvcPrint {

	/**
	 * Use the default print setting ({@code MockMvcPrint.SYSTEM_OUT} unless explicitly
	 * overridden).
	 */
	DEFAULT,

	/**
	 * Log MVC interactions at the {@code DEBUG} level.
	 */
	LOG_DEBUG,

	/**
	 * Print MVC interactions to {@code System.out}.
	 */
	SYSTEM_OUT,

	/**
	 * Print MVC interactions to {@code System.err}.
	 */
	SYSTEM_ERR,

	/**
	 * Do not print MVC interactions.
	 */
	NONE

}
