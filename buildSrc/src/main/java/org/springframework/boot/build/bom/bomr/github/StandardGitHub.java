/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr.github;

import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;

/**
 * Standard implementation of {@link GitHub}.
 *
 * @author Andy Wilkinson
 */
final class StandardGitHub implements GitHub {

	private final String username;

	private final String password;

	StandardGitHub(String username, String password) {
		this.username = username;
		this.password = password;
	}

	@Override
	public GitHubRepository getRepository(String organization, String name) {
		return new StandardGitHubRepository(createRestClient(organization, name));
	}

	private RestClient createRestClient(String organization, String name) {
		return RestClient.builder()
			.baseUrl("https://api.github.com/repos/" + organization + "/" + name + "/")
			.configureMessageConverters((converters) -> converters.disableDefaults()
				.withJsonConverter(new JacksonJsonHttpMessageConverter()))
			.requestInterceptor((request, body, execution) -> {
				request.getHeaders().add("User-Agent", StandardGitHub.this.username);
				request.getHeaders().add("Authorization", "Bearer " + StandardGitHub.this.password);
				request.getHeaders().add("Accept", MediaType.APPLICATION_JSON_VALUE);
				return execution.execute(request, body);
			})
			.build();
	}

}
