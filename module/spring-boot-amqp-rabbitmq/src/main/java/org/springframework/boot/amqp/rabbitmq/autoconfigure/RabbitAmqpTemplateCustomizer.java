/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.rabbitmq.autoconfigure;

import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;

/**
 * Callback interface that can be used to customize a {@link RabbitAmqpTemplate}.
 *
 * @author Eddú Meléndez
 * @since 4.2.0
 */
@FunctionalInterface
public interface RabbitAmqpTemplateCustomizer {

	/**
	 * Callback to customize a {@link RabbitAmqpTemplate} instance.
	 * @param rabbitAmqpTemplate the rabbitAmqpTemplate to customize
	 */
	void customize(RabbitAmqpTemplate rabbitAmqpTemplate);

}
