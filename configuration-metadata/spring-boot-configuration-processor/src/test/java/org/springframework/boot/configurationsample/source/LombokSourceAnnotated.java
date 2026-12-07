/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.source;

import lombok.Getter;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.TestNestedConfigurationProperty;

@Getter
@TestConfigurationProperties("example")
public class LombokSourceAnnotated {

	@TestNestedConfigurationProperty
	private final LombokSource nested = new LombokSource();

}
