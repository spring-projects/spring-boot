/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.activemq.autoconfigure;

import java.util.Collections;
import java.util.List;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.ActiveMQSslConnectionFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.boot.activemq.autoconfigure.ActiveMQProperties.Packages;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslManagerBundle;
import org.springframework.util.Assert;

/**
 * Class to configure an {@link ActiveMQConnectionFactory} instance from properties
 * defined in {@link ActiveMQProperties} and any
 * {@link ActiveMQConnectionFactoryCustomizer customizers}.
 *
 * @author Phillip Webb
 * @author Venil Noronha
 * @author Eddú Meléndez
 * @author Armen Petrosyan
 */
class ActiveMQConnectionFactoryConfigurer {

	private final ActiveMQProperties properties;

	private final List<ActiveMQConnectionFactoryCustomizer> factoryCustomizers;

	ActiveMQConnectionFactoryConfigurer(ActiveMQProperties properties,
			@Nullable List<ActiveMQConnectionFactoryCustomizer> factoryCustomizers) {
		Assert.notNull(properties, "'properties' must not be null");
		this.properties = properties;
		this.factoryCustomizers = (factoryCustomizers != null) ? factoryCustomizers : Collections.emptyList();
	}

	void configure(ActiveMQConnectionFactory factory) {
		if (this.properties.getCloseTimeout() != null) {
			factory.setCloseTimeout((int) this.properties.getCloseTimeout().toMillis());
		}
		factory.setNonBlockingRedelivery(this.properties.isNonBlockingRedelivery());
		if (this.properties.getSendTimeout() != null) {
			factory.setSendTimeout((int) this.properties.getSendTimeout().toMillis());
		}
		Packages packages = this.properties.getPackages();
		if (packages.getTrustAll() != null) {
			factory.setTrustAllPackages(packages.getTrustAll());
		}
		if (!packages.getTrusted().isEmpty()) {
			factory.setTrustedPackages(packages.getTrusted());
		}
		customize(factory);
	}

	private void customize(ActiveMQConnectionFactory connectionFactory) {
		for (ActiveMQConnectionFactoryCustomizer factoryCustomizer : this.factoryCustomizers) {
			factoryCustomizer.customize(connectionFactory);
		}
	}

	static ActiveMQConnectionFactory createConnectionFactory(ActiveMQConnectionDetails connectionDetails) {
		SslBundle sslBundle = connectionDetails.getSslBundle();
		if (sslBundle == null) {
			return new ActiveMQConnectionFactory(connectionDetails.getUser(), connectionDetails.getPassword(),
					connectionDetails.getBrokerUrl());
		}
		ActiveMQSslConnectionFactory connectionFactory = new ActiveMQSslConnectionFactory();
		configureSslConnectionFactory(connectionFactory, connectionDetails, sslBundle);
		return connectionFactory;
	}

	static void configureSslConnectionFactory(ActiveMQSslConnectionFactory connectionFactory,
			ActiveMQConnectionDetails connectionDetails, SslBundle sslBundle) {
		Assert.state(!sslBundle.getOptions().isSpecified(), "SSL Options cannot be specified with ActiveMQ");
		connectionFactory.setUserName(connectionDetails.getUser());
		connectionFactory.setPassword(connectionDetails.getPassword());
		connectionFactory.setBrokerURL(connectionDetails.getBrokerUrl());
		SslManagerBundle managers = sslBundle.getManagers();
		connectionFactory.setKeyAndTrustManagers(managers.getKeyManagers(), managers.getTrustManagers(), null);
	}

}
