/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.test.autoconfigure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link AutoConfigureTestGrpcTransport} with override attributes.
 *
 * @author Phillip Webb
 */
@ExtendWith(SpringExtension.class)
@AutoConfigureTestGrpcTransport(enableServlet = true, enableServerFactory = true, enableChannelFactory = true)
class AutoConfigureTestGrpcTransportOverrideTests {

	@Test
	void setsEnabledPropertiesToTrue(@Autowired Environment environment) {
		assertThat(environment.getProperty("spring.grpc.server.servlet.enabled", Boolean.class)).isTrue();
		assertThat(environment.getProperty("spring.grpc.server.factory.enabled", Boolean.class)).isTrue();
		assertThat(environment.getProperty("spring.grpc.client.channelfactory.enabled", Boolean.class)).isTrue();
	}

}
