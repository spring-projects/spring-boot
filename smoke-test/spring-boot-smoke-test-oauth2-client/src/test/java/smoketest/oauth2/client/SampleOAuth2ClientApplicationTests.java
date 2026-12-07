/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.oauth2.client;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.http.client.HttpRedirects;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
		properties = { "APP-CLIENT-ID=my-client-id", "APP-CLIENT-SECRET=my-client-secret",
				"YAHOO-CLIENT-ID=my-yahoo-client-id", "YAHOO-CLIENT-SECRET=my-yahoo-client-secret" })
@AutoConfigureRestTestClient
class SampleOAuth2ClientApplicationTests {

	@LocalServerPort
	private int port;

	@Autowired
	private RestTestClient rest;

	private RestTestClient nonFollowingRedirect() {
		return RestTestClient
			.bindToServer(ClientHttpRequestFactoryBuilder.detect()
				.build(HttpClientSettings.defaults().withRedirects(HttpRedirects.DONT_FOLLOW)))
			.baseUrl("http://localhost:" + this.port)
			.build();
	}

	@Test
	void everythingShouldRedirectToLogin() {
		RestTestClient.ResponseSpec response = nonFollowingRedirect().get().uri("/").exchange();
		response.expectStatus().isFound();
		response.expectHeader().location("/login");
	}

	@Test
	void loginShouldHaveAllOAuth2ClientsToChooseFrom() {
		this.rest.get()
			.uri("/login")
			.exchangeSuccessfully()
			.expectBody(String.class)
			.value((body) -> assertThat(body).contains("/oauth2/authorization/yahoo")
				.contains("/oauth2/authorization/github-client-1")
				.contains("/oauth2/authorization/github-client-2")
				.contains("/oauth2/authorization/github-repos"));
	}

}
