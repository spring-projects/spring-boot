/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.endpoint;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.configurationsample.TestEndpoint;
import org.springframework.boot.configurationsample.TestReadOperation;

/**
 * An endpoint that uses {@code Nullable} to signal an optional parameter.
 *
 * @author Wonyong Hwang
 */
@TestEndpoint(id = "nullable")
public class NullableParameterEndpoint {

	@TestReadOperation
	public String invoke(@Nullable String parameter) {
		return "test with " + parameter;
	}

}
