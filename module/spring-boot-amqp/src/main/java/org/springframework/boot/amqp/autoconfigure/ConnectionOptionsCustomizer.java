/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.autoconfigure;

import org.apache.qpid.protonj2.client.ConnectionOptions;

import org.springframework.amqp.client.AmqpConnectionFactory;

/**
 * Callback interface for customizing {@link ConnectionOptions} on the auto-configured
 * {@link AmqpConnectionFactory}.
 *
 * @author Stephane Nicoll
 * @since 4.2.0
 */
@FunctionalInterface
public interface ConnectionOptionsCustomizer {

	/**
	 * Customize the {@link ConnectionOptions}.
	 * @param connectionOptions the connection options to customize
	 */
	void customize(ConnectionOptions connectionOptions);

}
