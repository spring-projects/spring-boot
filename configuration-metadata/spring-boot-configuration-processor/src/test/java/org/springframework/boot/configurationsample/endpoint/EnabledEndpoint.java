/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.endpoint;

import org.springframework.boot.configurationsample.TestEndpoint;
import org.springframework.boot.configurationsample.TestReadOperation;

/**
 * An endpoint that is enabled unless configured explicitly.
 *
 * @author Stephane Nicoll
 */
@TestEndpoint(id = "enabled")
public class EnabledEndpoint {

	public String someMethod() {
		return "not a read operation";
	}

	@TestReadOperation
	public String retrieve(String parameter, Integer anotherParameter) {
		return "not a main read operation";
	}

}
