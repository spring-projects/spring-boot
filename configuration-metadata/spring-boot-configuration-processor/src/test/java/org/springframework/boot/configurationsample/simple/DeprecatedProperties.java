/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.simple;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Deprecated configuration properties.
 *
 * @author Stephane Nicoll
 * @deprecated deprecated
 */
@Deprecated
@TestConfigurationProperties("deprecated")
public class DeprecatedProperties {

	private String name;

	private String description;

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
