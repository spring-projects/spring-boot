/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationproperties.bindingnonstatic;

import java.util.List;

import org.springframework.boot.build.architecture.annotations.TestConfigurationPropertiesBinding;
import org.springframework.context.annotation.Bean;

public class BindingMethodNonStatic {

	@Bean
	@TestConfigurationPropertiesBinding
	public List<String> binder() {
		return List.of("hello", "world");
	}

}
