/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure.otlp;

/**
 * Transport used to send OTLP data.
 *
 * @author Moritz Halbritter
 * @since 4.0.0
 */
public enum Transport {

	/**
	 * HTTP transport.
	 */
	HTTP,

	/**
	 * gRPC transport.
	 */
	GRPC

}
