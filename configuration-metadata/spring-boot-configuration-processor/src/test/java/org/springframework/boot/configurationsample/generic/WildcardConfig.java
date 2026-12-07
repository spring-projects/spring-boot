/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.generic;

import java.util.List;
import java.util.Map;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Demonstrate properties with a wildcard type.
 *
 * @author Stephane Nicoll
 */
@TestConfigurationProperties("wildcard")
public class WildcardConfig {

	private Map<String, ? extends Number> stringToNumber;

	private List<? super Integer> integers;

	public Map<String, ? extends Number> getStringToNumber() {
		return this.stringToNumber;
	}

	public void setStringToNumber(Map<String, ? extends Number> stringToNumber) {
		this.stringToNumber = stringToNumber;
	}

	public List<? super Integer> getIntegers() {
		return this.integers;
	}

	public void setIntegers(List<? super Integer> integers) {
		this.integers = integers;
	}

}
