/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker.configuration;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * {@link DockerRegistryAuthentication} for
 * {@link DockerRegistryAuthentication#user(String, String, String, String)}.
 *
 * @author Scott Frederick
 */
class DockerRegistryTokenAuthentication extends JsonEncodedDockerRegistryAuthentication {

	@JsonProperty("identitytoken")
	private final String token;

	DockerRegistryTokenAuthentication(String token) {
		this.token = token;
		createAuthHeader();
	}

	String getToken() {
		return this.token;
	}

}
