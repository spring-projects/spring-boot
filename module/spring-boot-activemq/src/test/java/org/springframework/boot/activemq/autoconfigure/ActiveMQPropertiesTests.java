/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.activemq.autoconfigure;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ActiveMQProperties} and {@link ActiveMQConnectionFactoryConfigurer}.
 *
 * @author Stephane Nicoll
 * @author Aurélien Leboulanger
 * @author Venil Noronha
 * @author Eddú Meléndez
 * @author Armen Petrosyan
 */
class ActiveMQPropertiesTests {

	private static final String DEFAULT_EMBEDDED_BROKER_URL = "vm://localhost?broker.persistent=false";

	private static final String DEFAULT_NETWORK_BROKER_URL = "tcp://localhost:61616";

	private final ActiveMQProperties properties = new ActiveMQProperties();

	@Test
	void getBrokerUrlIsEmbeddedByDefault() {
		assertThat(this.properties.determineBrokerUrl()).isEqualTo(DEFAULT_EMBEDDED_BROKER_URL);
	}

	@Test
	void getBrokerUrlUseExplicitBrokerUrl() {
		this.properties.setBrokerUrl("tcp://activemq.example.com:71717");
		assertThat(this.properties.determineBrokerUrl()).isEqualTo("tcp://activemq.example.com:71717");
	}

	@Test
	void getBrokerUrlWithEmbeddedSetToFalse() {
		this.properties.getEmbedded().setEnabled(false);
		assertThat(this.properties.determineBrokerUrl()).isEqualTo(DEFAULT_NETWORK_BROKER_URL);
	}

	@Test
	void getExplicitBrokerUrlAlwaysWins() {
		this.properties.setBrokerUrl("tcp://activemq.example.com:71717");
		this.properties.getEmbedded().setEnabled(false);
		assertThat(this.properties.determineBrokerUrl()).isEqualTo("tcp://activemq.example.com:71717");
	}

	@Test
	void sslIsDisabledByDefault() {
		assertThat(this.properties.getSsl().isEnabled()).isFalse();
	}

	@Test
	void sslIsEnabledWhenBundleIsSet() {
		this.properties.getSsl().setBundle("test-bundle");
		assertThat(this.properties.getSsl().isEnabled()).isTrue();
	}

	@Test
	void sslCanBeDisabledWhenBundleIsSet() {
		this.properties.getSsl().setBundle("test-bundle");
		this.properties.getSsl().setEnabled(false);
		assertThat(this.properties.getSsl().isEnabled()).isFalse();
	}

	@Test
	void setTrustAllPackages() {
		ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
		this.properties.getPackages().setTrustAll(true);
		new ActiveMQConnectionFactoryConfigurer(this.properties, null).configure(factory);
		assertThat(factory.isTrustAllPackages()).isTrue();
	}

	@Test
	void setTrustedPackages() {
		ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
		this.properties.getPackages().setTrustAll(false);
		this.properties.getPackages().getTrusted().add("trusted.package");
		new ActiveMQConnectionFactoryConfigurer(this.properties, null).configure(factory);
		assertThat(factory.isTrustAllPackages()).isFalse();
		assertThat(factory.getTrustedPackages()).hasSize(1);
		assertThat(factory.getTrustedPackages().get(0)).isEqualTo("trusted.package");
	}

}
