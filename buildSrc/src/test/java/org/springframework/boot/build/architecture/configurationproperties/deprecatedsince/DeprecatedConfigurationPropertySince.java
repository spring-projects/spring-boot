/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationproperties.deprecatedsince;

import org.springframework.boot.build.architecture.annotations.TestDeprecatedConfigurationProperty;

public class DeprecatedConfigurationPropertySince {

	private String property;

	@TestDeprecatedConfigurationProperty(reason = "no longer used")
	@Deprecated
	public String getProperty() {
		return this.property;
	}

	public void setProperty(String property) {
		this.property = property;
	}

}
