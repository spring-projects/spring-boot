/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.specific;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Test that the same type can be registered several times if the prefix is different.
 *
 * @author Stephane Nicoll
 */
public class DoubleRegistrationProperties {

	@TestConfigurationProperties("one")
	public SimplePojo one() {
		return new SimplePojo();
	}

	@TestConfigurationProperties("two")
	public SimplePojo two() {
		return new SimplePojo();
	}

}
