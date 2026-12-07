/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.jmx;

import org.jspecify.annotations.Nullable;

/**
 * Test {@link JmxOperationResponseMapper} implementation.
 *
 * @author Stephane Nicoll
 */
class TestJmxOperationResponseMapper implements JmxOperationResponseMapper {

	@Override
	public @Nullable Object mapResponse(@Nullable Object response) {
		return response;
	}

	@Override
	public Class<?> mapResponseType(Class<?> responseType) {
		return responseType;
	}

}
