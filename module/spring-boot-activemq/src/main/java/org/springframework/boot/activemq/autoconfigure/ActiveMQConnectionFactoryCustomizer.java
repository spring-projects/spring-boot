/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.activemq.autoconfigure;

import org.apache.activemq.ActiveMQConnectionFactory;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link ActiveMQConnectionFactory} to fine-tune its auto-configuration.
 *
 * @author Stephane Nicoll
 * @since 4.0.0
 */
@FunctionalInterface
public interface ActiveMQConnectionFactoryCustomizer {

	/**
	 * Customize the {@link ActiveMQConnectionFactory}.
	 * @param factory the factory to customize
	 */
	void customize(ActiveMQConnectionFactory factory);

}
