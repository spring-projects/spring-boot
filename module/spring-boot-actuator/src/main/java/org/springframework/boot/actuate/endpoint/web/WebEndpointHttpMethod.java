/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.web;

/**
 * An enumeration of HTTP methods supported by web endpoint operations.
 *
 * @author Andy Wilkinson
 * @since 2.0.0
 */
public enum WebEndpointHttpMethod {

	/**
	 * An HTTP GET request.
	 */
	GET,

	/**
	 * An HTTP POST request.
	 */
	POST,

	/**
	 * An HTTP DELETE request.
	 */
	DELETE

}
