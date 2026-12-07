/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationproperties.classprefixandignore;

import org.springframework.boot.build.architecture.annotations.TestConfigurationProperties;

@TestConfigurationProperties(prefix = "testing", ignoreUnknownFields = false)
public class ConfigurationPropertiesWithPrefixAndIgnore {

	private String property;

	public String getProperty() {
		return this.property;
	}

	public void setProperty(String property) {
		this.property = property;
	}

}
