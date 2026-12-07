/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jackson2.mixed;

import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SampleJackson2MixedApplication} when Jackson 3 is preferred.
 *
 * @author Andy Wilkinson
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
		properties = "spring.http.converters.preferred-json-mapper=jackson")
@AutoConfigureRestTestClient
class SampleJackson2MixedApplicationWithJackson3PreferredTests {

	@Autowired
	RestTestClient rest;

	@Test
	void jacksonIsUsedForHttpMessageConversion() {
		this.rest.get().uri("/names").exchange().expectBody().json("[\"JACKSON:Spring:Boot\"]");
	}

	@Test
	void jacksonIsUsedForActuatorEndpoints() {
		this.rest.get().uri("/actuator/names").exchange().expectBody().json("[\"JACKSON:Spring:Boot\"]");
	}

	@Test
	@SuppressWarnings("unchecked")
	void configPropsShouldReturnOk() {
		this.rest.get()
			.uri("/actuator/configprops")
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(Map.class)
			.value((body) -> assertThat(body).containsOnlyKeys("contexts"));
	}

	@Test
	@SuppressWarnings("unchecked")
	void actuatorLinksShouldReturnOk() {
		this.rest.get()
			.uri("/actuator")
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(Map.class)
			.value((body) -> assertThat(body).containsOnlyKeys("_links"));
	}

}
