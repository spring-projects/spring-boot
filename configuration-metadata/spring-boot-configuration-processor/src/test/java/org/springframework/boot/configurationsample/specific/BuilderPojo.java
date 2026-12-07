/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.specific;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Sample with builder style setters.
 *
 * @author Stephane Nicoll
 */
@TestConfigurationProperties("builder")
public class BuilderPojo {

	private String name;

	public String getName() {
		return this.name;
	}

	public BuilderPojo setName(String name) {
		this.name = name;
		return this;
	}

}
