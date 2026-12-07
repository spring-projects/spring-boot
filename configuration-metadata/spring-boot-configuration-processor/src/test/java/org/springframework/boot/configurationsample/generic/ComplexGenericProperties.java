/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.generic;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.TestNestedConfigurationProperty;

/**
 * More advanced generic setup.
 *
 * @author Stephane Nicoll
 */
@TestConfigurationProperties("generic")
public class ComplexGenericProperties {

	@TestNestedConfigurationProperty
	private final UpperBoundGenericPojo<Test> test = new UpperBoundGenericPojo<>();

	public UpperBoundGenericPojo<Test> getTest() {
		return this.test;
	}

	public enum Test {

		ONE, TWO, THREE

	}

}
