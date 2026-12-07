/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationproperties.classvalueonly;

import org.springframework.boot.build.architecture.annotations.TestConfigurationProperties;

@TestConfigurationProperties("testing")
public class ConfigurationPropertiesWithValueOnly {

	private String property;

	public String getProperty() {
		return this.property;
	}

	public void setProperty(String property) {
		this.property = property;
	}

}
