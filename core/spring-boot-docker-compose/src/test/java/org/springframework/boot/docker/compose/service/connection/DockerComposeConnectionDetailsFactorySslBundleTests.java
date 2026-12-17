/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.service.connection;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.docker.compose.core.RunningService;
import org.springframework.boot.ssl.SslBundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for the SSL bundle support of {@link DockerComposeConnectionDetailsFactory}.
 *
 * @author Daksh Khungla
 */
class DockerComposeConnectionDetailsFactorySslBundleTests {

	private final RunningService service = mock(RunningService.class);

	private final Map<String, String> labels = new LinkedHashMap<>();

	DockerComposeConnectionDetailsFactorySslBundleTests() {
		given(this.service.labels()).willReturn(this.labels);
	}

	@Test
	void sslBundleUsesKeyPasswordAndKeyAliasLabels() {
		this.labels.put("org.springframework.boot.sslbundle.jks.keystore.location", "classpath:keystore.jks");
		this.labels.put("org.springframework.boot.sslbundle.jks.key.alias", "test-alias");
		this.labels.put("org.springframework.boot.sslbundle.jks.key.password", "test-password");
		SslBundle bundle = new TestConnectionDetails(this.service).getSslBundle(this.service);
		assertThat(bundle).isNotNull();
		assertThat(bundle.getKey().getAlias()).isEqualTo("test-alias");
		assertThat(bundle.getKey().getPassword()).isEqualTo("test-password");
	}

	static class TestConnectionDetails extends DockerComposeConnectionDetailsFactory.DockerComposeConnectionDetails {

		TestConnectionDetails(RunningService service) {
			super(service);
		}

	}

}
