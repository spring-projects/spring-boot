/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.docker.compose;

import org.springframework.boot.amqp.autoconfigure.AmqpConnectionDetails;
import org.springframework.boot.amqp.autoconfigure.AmqpConnectionDetails.Address;
import org.springframework.boot.docker.compose.service.connection.test.DockerComposeTest;
import org.springframework.boot.testsupport.container.TestImage;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link ArtemisAmqpDockerComposeConnectionDetailsFactory}.
 *
 * @author Stephane Nicoll
 */
class ArtemisAmqpDockerComposeConnectionDetailsFactoryIntegrationTests {

	@DockerComposeTest(composeFile = "artemis-compose.yaml", image = TestImage.ARTEMIS)
	void runCreatesConnectionDetails(AmqpConnectionDetails connectionDetails) {
		assertThat(connectionDetails.getUsername()).isEqualTo("root");
		assertThat(connectionDetails.getPassword()).isEqualTo("secret");
		Address address = connectionDetails.getAddress();
		assertThat(address.host()).isNotNull();
		assertThat(address.port()).isGreaterThan(0);
	}

}
