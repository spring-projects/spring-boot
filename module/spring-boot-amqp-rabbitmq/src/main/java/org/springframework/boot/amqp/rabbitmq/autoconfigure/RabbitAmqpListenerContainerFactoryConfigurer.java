/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.rabbitmq.autoconfigure;

import java.time.Duration;

import org.jspecify.annotations.Nullable;

import org.springframework.amqp.rabbitmq.client.config.RabbitAmqpListenerContainerFactory;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.amqp.rabbitmq.autoconfigure.AmqpRabbitProperties.Listener;
import org.springframework.boot.amqp.rabbitmq.autoconfigure.AmqpRabbitProperties.Listener.Batch;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.util.Assert;

/**
 * Configure {@link RabbitAmqpListenerContainerFactory} with sensible defaults tuned using
 * configuration properties.
 * <p>
 * Can be injected into application code and used to define a custom
 * {@code RabbitAmqpListenerContainerFactory} whose configuration is based upon that
 * produced by auto-configuration.
 *
 * @author Stephane Nicoll
 * @since 4.2.0
 */
public final class RabbitAmqpListenerContainerFactoryConfigurer {

	private final AmqpRabbitProperties properties;

	private @Nullable MessageConverter messageConverter;

	private @Nullable TaskScheduler taskScheduler;

	/**
	 * Creates a new configurer that will use the given {@code properties}.
	 * @param properties the properties to use
	 */
	public RabbitAmqpListenerContainerFactoryConfigurer(AmqpRabbitProperties properties) {
		this.properties = properties;
	}

	/**
	 * Set the {@link MessageConverter} to use or {@code null} if the out-of-the-box
	 * converter should be used.
	 * @param messageConverter the {@link MessageConverter}
	 */
	void setMessageConverter(@Nullable MessageConverter messageConverter) {
		this.messageConverter = messageConverter;
	}

	/**
	 * Set the {@link TaskScheduler} to use or {@code null} if the default should be used.
	 * @param taskScheduler the {@link TaskScheduler}
	 */
	void setTaskScheduler(@Nullable TaskScheduler taskScheduler) {
		this.taskScheduler = taskScheduler;
	}

	/**
	 * Configure the specified {@link RabbitAmqpListenerContainerFactory}. The factory can
	 * be further tuned and default settings can be overridden.
	 * @param factory the {@link RabbitAmqpListenerContainerFactory} instance to configure
	 */
	public void configure(RabbitAmqpListenerContainerFactory factory) {
		Assert.notNull(factory, "'factory' must not be null");
		PropertyMapper map = PropertyMapper.get();
		map.from(this.messageConverter).to(factory::setMessageConverter);
		map.from(this.taskScheduler).to(factory::setTaskScheduler);
		Listener listenerProperties = this.properties.getListener();
		map.from(listenerProperties.isObservationEnabled()).to(factory::setObservationEnabled);
		Batch batchProperties = listenerProperties.getBatch();
		map.from(batchProperties.getSize()).to(factory::setBatchSize);
		map.from(batchProperties.getReceiveTimeout()).as(Duration::toMillis).to(factory::setBatchReceiveTimeout);
	}

}
