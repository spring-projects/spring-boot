/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.restclient;

import org.junit.jupiter.api.Test;

import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.Builder;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Tests for building a {@link RestClient} from a {@link RestTemplateBuilder}.
 *
 * @author Scott Frederick
 * @deprecated since 4.2.0 for removal in 4.4.0
 */
@Deprecated(since = "4.2.0", forRemoval = true)
@SuppressWarnings("removal")
class RestClientWithRestTemplateBuilderTests {

	@Test
	void buildUsingRestTemplateBuilderRootUri() {
		RestTemplate restTemplate = new RestTemplateBuilder().baseUri("https://resttemplate.example.com").build();
		RestClient.Builder builder = RestClient.builder(restTemplate);
		RestClient client = buildMockedClient(builder, "https://resttemplate.example.com/test");
		assertThat(client.get().uri("/test").retrieve().toBodilessEntity().getStatusCode().is2xxSuccessful()).isTrue();
	}

	@Test
	void buildUsingRestClientBuilderBaseUrl() {
		RestTemplate restTemplate = new RestTemplateBuilder().build();
		RestClient.Builder builder = RestClient.builder(restTemplate).baseUrl("https://restclient.example.com");
		RestClient client = buildMockedClient(builder, "https://restclient.example.com/test");
		assertThat(client.get().uri("/test").retrieve().toBodilessEntity().getStatusCode().is2xxSuccessful()).isTrue();
	}

	@Test
	void buildRestTemplateBuilderRootUriAndRestClientBuilderBaseUrl() {
		RestTemplate restTemplate = new RestTemplateBuilder().baseUri("https://resttemplate.example.com").build();
		RestClient.Builder builder = RestClient.builder(restTemplate).baseUrl("https://restclient.example.com");
		RestClient client = buildMockedClient(builder, "https://resttemplate.example.com/test");
		assertThat(client.get().uri("/test").retrieve().toBodilessEntity().getStatusCode().is2xxSuccessful()).isTrue();
	}

	private RestClient buildMockedClient(Builder builder, String url) {
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(url)).andRespond(withSuccess());
		return builder.build();
	}

}
