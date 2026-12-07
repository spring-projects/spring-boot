/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.jackson;

import tools.jackson.databind.json.JsonMapper;

import org.springframework.boot.actuate.endpoint.OperationResponseBody;

/**
 * Interface used to supply the {@link JsonMapper} that should be used when serializing
 * endpoint results.
 *
 * @author Phillip Webb
 * @since 4.0.0
 * @see OperationResponseBody
 */
@FunctionalInterface
public interface EndpointJsonMapper {

	/**
	 * Return the {@link JsonMapper} that should be used to serialize
	 * {@link OperationResponseBody} endpoint results.
	 * @return the object mapper
	 */
	JsonMapper get();

}
