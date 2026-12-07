/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.testcontainers;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.testcontainers.activemq.ArtemisContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.springframework.amqp.client.AmqpClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.amqp.autoconfigure.AmqpAutoConfiguration;
import org.springframework.boot.amqp.autoconfigure.AmqpConnectionDetails;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.testsupport.container.TestImage;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ArtemisAmqpContainerConnectionDetailsFactory}.
 *
 * @author Stephane Nicoll
 * @author Eddú Meléndez
 */
@SpringJUnitConfig
@Testcontainers(disabledWithoutDocker = true)
class ArtemisAmqpContainerConnectionDetailsFactoryIntegrationTests {

	private static final String QUEUE_NAME = UUID.randomUUID().toString();

	@Container
	@ServiceConnection
	static final ArtemisContainer container = TestImage.ARTEMIS_LEGACY
		.container((setup) -> setup.withEnv("EXTRA_ARGS", "--queues %s:anycast".formatted(QUEUE_NAME)));

	@Autowired(required = false)
	private AmqpConnectionDetails connectionDetails;

	@Autowired
	private AmqpClient amqpClient;

	@Test
	void connectionCanBeMadeToArtemisContainer() throws Exception {
		assertThat(this.connectionDetails).isNotNull();
		this.amqpClient.to(QUEUE_NAME).body("test message").send();
		Object message = this.amqpClient.from(QUEUE_NAME).receiveAndConvert().get(4, TimeUnit.MINUTES);
		assertThat(message).isEqualTo("test message");
	}

	@Configuration(proxyBeanMethods = false)
	@ImportAutoConfiguration(AmqpAutoConfiguration.class)
	static class TestConfiguration {

	}

}
