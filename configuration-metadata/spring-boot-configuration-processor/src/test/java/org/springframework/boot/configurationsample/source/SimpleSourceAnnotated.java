/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.source;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.TestNestedConfigurationProperty;

@TestConfigurationProperties("example")
public class SimpleSourceAnnotated {

	@TestNestedConfigurationProperty
	private final SimpleSource nested = new SimpleSource();

	public SimpleSource getNested() {
		return this.nested;
	}

}
