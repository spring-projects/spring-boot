/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.hateoas;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class SampleHateoasApplicationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Test
	void hasHalLinksWhenAnythingIsAcceptable() {
		this.restTestClient.get().uri("/customers/1").exchangeSuccessfully().expectBody(String.class).value((body) -> {
			assertThat(body).startsWith("{\"_links\":{\"self\":{\"href\"");
			assertThat(body).endsWith(",\"id\":1,\"firstName\":\"Oliver\",\"lastName\":\"Gierke\"}");
		});
	}

	@Test
	void hasHalLinksWhenJsonIsAcceptable() {
		this.restTestClient.get()
			.uri("/customers/1")
			.accept(MediaType.APPLICATION_JSON)
			.exchangeSuccessfully()
			.expectBody(String.class)
			.value((body) -> {
				assertThat(body).startsWith("{\"_links\":{\"self\":{\"href\"");
				assertThat(body).endsWith(",\"id\":1,\"firstName\":\"Oliver\",\"lastName\":\"Gierke\"}");
			});
	}

	@Test
	void producesJsonWhenXmlIsPreferred() {
		this.restTestClient.get()
			.uri("/customers/1")
			.header(HttpHeaders.ACCEPT, "application/xml;q=0.9,application/json;q=0.8")
			.exchangeSuccessfully()
			.expectHeader()
			.contentType(MediaType.APPLICATION_JSON);
	}

}
