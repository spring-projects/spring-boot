/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.source.generation;

import org.springframework.boot.configurationsample.TestConfigurationPropertiesSource;
import org.springframework.boot.configurationsample.TestDefaultValue;

@TestConfigurationPropertiesSource
public class ImmutablePropertiesSource {

	/**
	 * Description of this simple property.
	 */
	@SuppressWarnings("unused")
	private final String name;

	/**
	 * Whether it is enabled.
	 */
	@SuppressWarnings("unused")
	private final boolean enabled;

	public ImmutablePropertiesSource(@TestDefaultValue("boot") String name, boolean enabled) {
		this.name = name;
		this.enabled = enabled;
	}

}
