/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.ssl;

/**
 * Exposes the Spring Boot version for SSL Provider use.
 *
 * @author Phillip Webb
 */
final class SpringBootProviderVersion {

	private SpringBootProviderVersion() {
	}

	/**
	 * Return the full version string of the present Spring Boot codebase.
	 * @return the version of Spring Boot
	 */
	static String get() {
		return "${springBootVersion}";
	}

}
