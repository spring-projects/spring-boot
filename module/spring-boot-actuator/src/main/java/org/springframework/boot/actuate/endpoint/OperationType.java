/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint;

/**
 * An enumeration of the different types of operation supported by an endpoint.
 *
 * @author Andy Wilkinson
 * @since 2.0.0
 * @see Operation
 */
public enum OperationType {

	/**
	 * A read operation.
	 */
	READ,

	/**
	 * A write operation.
	 */
	WRITE,

	/**
	 * A delete operation.
	 */
	DELETE

}
