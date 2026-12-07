/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.inheritance;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

public class OverrideChildPropertiesConfig {

	@TestConfigurationProperties("inheritance")
	public OverrideChildProperties overrideChildProperties() {
		return new OverrideChildProperties();
	}

}
