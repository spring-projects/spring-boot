/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.actuator.customsecurity;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Integration test for cors preflight requests to management endpoints.
 *
 * @author Madhura Bhave
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("cors")
@AutoConfigureRestTestClient
class CorsSampleActuatorApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void endpointShouldReturnUnauthorized() {
		this.restTestClient.get().uri("/actuator/env").exchange().expectStatus().isUnauthorized();
	}

	@Test
	void preflightRequestToEndpointShouldReturnOk() {
		this.restTestClient.options().uri("/actuator/env").headers((headers) -> {
			headers.set("Origin", "http://localhost:8080");
			headers.set("Access-Control-Request-Method", "GET");
		}).exchange().expectStatus().isOk();
	}

	@Test
	void preflightRequestWhenCorsConfigInvalidShouldReturnForbidden() {
		this.restTestClient.options().uri("/actuator/env").headers((headers) -> {
			headers.set("Origin", "http://localhost:9095");
			headers.set("Access-Control-Request-Method", "GET");
		}).exchange().expectStatus().isForbidden();
	}

}
