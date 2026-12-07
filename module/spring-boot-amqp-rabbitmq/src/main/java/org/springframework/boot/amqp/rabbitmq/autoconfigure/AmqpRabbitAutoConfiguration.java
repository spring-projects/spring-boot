/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.rabbitmq.autoconfigure;

import javax.net.ssl.SSLContext;

import com.rabbitmq.client.amqp.Connection;
import com.rabbitmq.client.amqp.ConnectionSettings.TlsSettings;
import com.rabbitmq.client.amqp.CredentialsProvider;
import com.rabbitmq.client.amqp.Environment;
import com.rabbitmq.client.amqp.impl.AmqpEnvironmentBuilder;
import com.rabbitmq.client.amqp.impl.AmqpEnvironmentBuilder.EnvironmentConnectionSettings;
import org.jspecify.annotations.Nullable;

import org.springframework.amqp.rabbitmq.client.AmqpConnectionFactory;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpAdmin;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;
import org.springframework.amqp.rabbitmq.client.SingleAmqpConnectionFactory;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.amqp.rabbitmq.autoconfigure.AmqpRabbitConnectionDetails.Address;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.task.TaskSchedulingAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.ssl.SslOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Auto-configuration for AMQP 1.0 support with RabbitMQ.
 *
 * @author Eddú Meléndez
 * @since 4.2.0
 */
@AutoConfiguration(after = TaskSchedulingAutoConfiguration.class)
@ConditionalOnClass({ RabbitAmqpTemplate.class, Connection.class })
@EnableConfigurationProperties(AmqpRabbitProperties.class)
@Import(AmqpRabbitAnnotationDrivenConfiguration.class)
public final class AmqpRabbitAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	AmqpRabbitConnectionDetails amqpRabbitConnectionDetails(AmqpRabbitProperties properties,
			@Nullable SslBundles sslBundles) {
		return new PropertiesAmqpRabbitConnectionDetails(properties, sslBundles);
	}

	@Bean
	@ConditionalOnMissingBean
	Environment amqpRabbitEnvironment(AmqpRabbitConnectionDetails connectionDetails,
			ObjectProvider<AmqpEnvironmentCustomizer> customizers,
			ObjectProvider<CredentialsProvider> credentialsProvider) {
		PropertyMapper map = PropertyMapper.get();
		EnvironmentConnectionSettings environmentConnectionSettings = new AmqpEnvironmentBuilder().connectionSettings();
		Address address = connectionDetails.getAddress();
		map.from(address::host).to(environmentConnectionSettings::host);
		map.from(address::port).to(environmentConnectionSettings::port);
		map.from(connectionDetails::getUsername).to(environmentConnectionSettings::username);
		map.from(connectionDetails::getPassword).to(environmentConnectionSettings::password);
		map.from(connectionDetails::getVirtualHost).to(environmentConnectionSettings::virtualHost);
		map.from(credentialsProvider::getIfAvailable).to(environmentConnectionSettings::credentialsProvider);
		SslBundle sslBundle = connectionDetails.getSslBundle();
		if (sslBundle != null) {
			SSLContext sslContext = sslBundle.createSslContext();
			TlsSettings<?> tls = environmentConnectionSettings.tls().sslContext(sslContext);
			SslOptions options = sslBundle.getOptions();
			map.from(options::getCiphers).to(tls::ciphers);
			map.from(options::getEnabledProtocols)
				.to((protocols) -> tls.sslEngineCustomizer((engine) -> engine.setEnabledProtocols(protocols)));
		}
		AmqpEnvironmentBuilder builder = environmentConnectionSettings.environmentBuilder();
		customizers.orderedStream().forEach((customizer) -> customizer.customize(builder));
		return builder.build();
	}

	@Bean
	@ConditionalOnMissingBean
	AmqpConnectionFactory amqpRabbitConnectionFactory(Environment environment) {
		return new SingleAmqpConnectionFactory(environment);
	}

	@Bean
	@ConditionalOnMissingBean
	RabbitAmqpTemplate rabbitAmqpTemplate(AmqpConnectionFactory connectionFactory, AmqpRabbitProperties properties,
			ObjectProvider<RabbitAmqpTemplateCustomizer> customizers,
			ObjectProvider<MessageConverter> messageConverter) {
		RabbitAmqpTemplate rabbitAmqpTemplate = new RabbitAmqpTemplate(connectionFactory);
		messageConverter.ifAvailable(rabbitAmqpTemplate::setMessageConverter);
		AmqpRabbitProperties.Template templateProperties = properties.getTemplate();

		PropertyMapper map = PropertyMapper.get();
		map.from(templateProperties::getDefaultReceiveQueue).to(rabbitAmqpTemplate::setReceiveQueue);
		map.from(templateProperties::getExchange).to(rabbitAmqpTemplate::setExchange);
		map.from(templateProperties::getRoutingKey).to(rabbitAmqpTemplate::setRoutingKey);

		customizers.orderedStream().forEach((customizer) -> customizer.customize(rabbitAmqpTemplate));
		return rabbitAmqpTemplate;
	}

	@Bean
	@ConditionalOnMissingBean
	RabbitAmqpAdmin rabbitAmqpAdmin(AmqpConnectionFactory connectionFactory) {
		return new RabbitAmqpAdmin(connectionFactory);
	}

}
