/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.source;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.TestNestedConfigurationProperty;

@TestConfigurationProperties("example")
public class ConcreteSourceAnnotated {

	@TestNestedConfigurationProperty
	private final ConcreteSource nested = new ConcreteSource();

	public ConcreteSource getNested() {
		return this.nested;
	}

}
