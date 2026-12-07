/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.pulsar.docker.compose;

import org.springframework.boot.docker.compose.service.connection.test.DockerComposeTest;
import org.springframework.boot.pulsar.autoconfigure.PulsarConnectionDetails;
import org.springframework.boot.testsupport.container.TestImage;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for {@link PulsarDockerComposeConnectionDetailsFactory}.
 *
 * @author Chris Bono
 */
@SuppressWarnings("removal")
class PulsarDockerComposeConnectionDetailsFactoryIntegrationTests {

	@DockerComposeTest(composeFile = "pulsar-compose.yaml", image = TestImage.PULSAR)
	void runCreatesConnectionDetails(PulsarConnectionDetails connectionDetails) {
		assertThat(connectionDetails).isNotNull();
		assertThat(connectionDetails.getBrokerUrl()).matches("^pulsar://\\S+:\\d+");
		assertThat(connectionDetails.getAdminUrl()).matches("^http://\\S+:\\d+");
	}

}
