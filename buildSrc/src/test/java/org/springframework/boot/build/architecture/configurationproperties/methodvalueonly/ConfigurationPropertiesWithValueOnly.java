/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationproperties.methodvalueonly;

import org.springframework.boot.build.architecture.annotations.TestConfigurationProperties;

public class ConfigurationPropertiesWithValueOnly {

	private String property;

	@TestConfigurationProperties("testing")
	public String getProperty() {
		return this.property;
	}

	public void setProperty(String property) {
		this.property = property;
	}

}
