/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationproperties.methodprefixandignore;

import org.springframework.boot.build.architecture.annotations.TestConfigurationProperties;

public class ConfigurationPropertiesWithPrefixAndIgnore {

	private String property;

	@TestConfigurationProperties(prefix = "testing", ignoreInvalidFields = true)
	public String getProperty() {
		return this.property;
	}

	public void setProperty(String property) {
		this.property = property;
	}

}
