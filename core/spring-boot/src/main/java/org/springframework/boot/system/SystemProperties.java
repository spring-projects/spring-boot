/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.system;

import org.jspecify.annotations.Nullable;

/**
 * Access to system properties.
 *
 * @author Phillip Webb
 * @since 2.0.0
 */
public final class SystemProperties {

	private SystemProperties() {
	}

	public static @Nullable String get(String... properties) {
		for (String property : properties) {
			try {
				String override = System.getProperty(property);
				override = (override != null) ? override : System.getenv(property);
				if (override != null) {
					return override;
				}
			}
			catch (Throwable ex) {
				System.err.println("Could not resolve '" + property + "' as system property: " + ex);
			}
		}
		return null;
	}

}
