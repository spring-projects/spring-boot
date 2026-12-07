/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.source.generation;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.configurationsample.TestConfigurationPropertiesSource;

@Getter
@Setter
@TestConfigurationPropertiesSource
public class LombokPropertiesSource {

	/**
	 * Description of this simple property.
	 */
	@SuppressWarnings("unused")
	private String name = "boot";

	/**
	 * Whether it is enabled.
	 */
	@SuppressWarnings("unused")
	private boolean enabled;

}
