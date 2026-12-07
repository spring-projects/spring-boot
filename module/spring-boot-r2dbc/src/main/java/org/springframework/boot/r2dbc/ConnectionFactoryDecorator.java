/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc;

import io.r2dbc.spi.ConnectionFactory;

/**
 * Decorator for {@link ConnectionFactory connection factories}.
 *
 * @author Moritz Halbritter
 * @since 3.2.0
 * @see ConnectionFactoryBuilder
 */
@FunctionalInterface
public interface ConnectionFactoryDecorator {

	/**
	 * Decorates the given {@link ConnectionFactory}.
	 * @param delegate the connection factory which should be decorated
	 * @return the decorated connection factory
	 */
	ConnectionFactory decorate(ConnectionFactory delegate);

}
