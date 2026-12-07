/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.jmx;

import org.jspecify.annotations.Nullable;

/**
 * Maps an operation's response to a JMX-friendly form.
 *
 * @author Stephane Nicoll
 * @since 2.0.0
 */
public interface JmxOperationResponseMapper {

	/**
	 * Map the response type to its JMX compliant counterpart.
	 * @param responseType the operation's response type
	 * @return the JMX compliant type
	 */
	Class<?> mapResponseType(Class<?> responseType);

	/**
	 * Map the operation's response so that it can be consumed by a JMX compliant client.
	 * @param response the operation's response
	 * @return the {@code response}, in a JMX compliant format
	 */
	@Nullable Object mapResponse(@Nullable Object response);

}
