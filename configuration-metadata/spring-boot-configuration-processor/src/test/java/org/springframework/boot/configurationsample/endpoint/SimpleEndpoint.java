/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.endpoint;

import org.springframework.boot.configurationsample.TestEndpoint;
import org.springframework.boot.configurationsample.TestReadOperation;

/**
 * A simple endpoint with no default override.
 *
 * @author Stephane Nicoll
 */
@TestEndpoint(id = "simple")
public class SimpleEndpoint {

	@TestReadOperation
	public String invoke() {
		return "test";
	}

}
