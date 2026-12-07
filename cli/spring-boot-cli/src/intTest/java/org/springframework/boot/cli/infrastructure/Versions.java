/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cli.infrastructure;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Provides access to the current Boot version by referring to {@code gradle.properties}.
 *
 * @author Andy Wilkinson
 */
final class Versions {

	private Versions() {
	}

	static String getBootVersion() {
		Properties gradleProperties = new Properties();
		try (FileInputStream input = new FileInputStream("../../gradle.properties")) {
			gradleProperties.load(input);
			return gradleProperties.getProperty("version");
		}
		catch (IOException ex) {
			throw new RuntimeException(ex);
		}
	}

}
