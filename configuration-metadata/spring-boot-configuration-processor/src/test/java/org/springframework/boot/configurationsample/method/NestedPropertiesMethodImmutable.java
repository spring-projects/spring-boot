/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.method;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.TestNestedConfigurationProperty;

@TestConfigurationProperties("immutable-nested")
public class NestedPropertiesMethodImmutable {

	private final NestedProperty nested;

	NestedPropertiesMethodImmutable(NestedProperty nested) {
		this.nested = nested;

	}

	@TestNestedConfigurationProperty
	public NestedProperty getNested() {
		return this.nested;
	}

}
