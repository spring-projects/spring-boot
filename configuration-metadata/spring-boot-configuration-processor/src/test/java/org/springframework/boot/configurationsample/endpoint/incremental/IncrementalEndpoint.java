/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.endpoint.incremental;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.configurationsample.TestEndpoint;
import org.springframework.boot.configurationsample.TestReadOperation;

/**
 * An endpoint that is enabled by default.
 *
 * @author Stephane Nicoll
 */
@TestEndpoint(id = "incremental")
public class IncrementalEndpoint {

	@TestReadOperation
	public String invoke(@Nullable String param) {
		return "test";
	}

}
