/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.integrationtest;

import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.assertj.ApplicationContextAssertProvider;
import org.springframework.boot.test.context.runner.AbstractApplicationContextRunner;
import org.springframework.boot.test.context.runner.ContextConsumer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Abstract base class for health groups with an additional path.
 *
 * @param <T> the runner
 * @param <C> the application context type
 * @param <A> the assertions
 * @author Madhura Bhave
 * @author Wan bin yu
 */
public abstract class AbstractHealthEndpointAdditionalPathIntegrationTests<T extends AbstractApplicationContextRunner<T, C, A>, C extends ConfigurableApplicationContext, A extends ApplicationContextAssertProvider<A, C>> {

	private final T runner;

	protected AbstractHealthEndpointAdditionalPathIntegrationTests(T runner) {
		this.runner = runner;
	}

	@Test
	void groupIsAvailableAtAdditionalPath() {
		this.runner
			.withPropertyValues("management.endpoint.health.group.live.include=diskSpace",
					"management.endpoint.health.group.live.additional-path=server:/healthz",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient(this::testResponse, "local.server.port"));
	}

	@Test
	void groupIsAvailableAtAdditionalPathWithMultipleSegments() {
		this.runner
			.withPropertyValues("management.endpoint.health.group.live.include=diskSpace",
					"management.endpoint.health.group.live.additional-path=server:/myBasePath/health",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient((client) -> testResponses(client, "/myBasePath/health"), "local.server.port"));
	}

	@Test
	void multipleGroupsAreAvailableAtAdditionalPaths() {
		this.runner
			.withPropertyValues("management.endpoint.health.group.one.include=diskSpace",
					"management.endpoint.health.group.two.include=diskSpace",
					"management.endpoint.health.group.one.additional-path=server:/alpha",
					"management.endpoint.health.group.two.additional-path=server:/bravo",
					"management.endpoint.health.group.one.show-components=always",
					"management.endpoint.health.group.two.show-components=always")
			.run(withWebTestClient((client) -> testResponses(client, "/alpha", "/bravo"), "local.server.port"));
	}

	@Test
	void healthComponentIsAvailableWhenMultiSegmentAdditionalPathIsConfigured() {
		this.runner
			.withPropertyValues("management.endpoint.health.show-components=always",
					"management.endpoint.health.group.live.include=diskSpace",
					"management.endpoint.health.group.live.additional-path=server:/myBasePath/health",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient((client) -> {
				testResponses(client, "/myBasePath/health");
				client.get()
					.uri("/actuator/health/diskSpace")
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus()
					.isOk()
					.expectBody()
					.jsonPath("status")
					.isEqualTo("UP");
			}, "local.server.port"));
	}

	@Test
	void groupIsAvailableAtAdditionalPathWithoutSlash() {
		this.runner
			.withPropertyValues("management.endpoint.health.group.live.include=diskSpace",
					"management.endpoint.health.group.live.additional-path=server:healthz",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient(this::testResponse, "local.server.port"));
	}

	@Test
	void groupIsAvailableAtAdditionalPathOnManagementPort() {
		this.runner
			.withPropertyValues("management.endpoint.health.group.live.include=diskSpace", "management.server.port=0",
					"management.endpoint.health.group.live.additional-path=management:healthz",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient(this::testResponse, "local.management.port"));
	}

	@Test
	void groupIsAvailableAtAdditionalPathOnServerPortWithDifferentManagementPort() {
		this.runner
			.withPropertyValues("management.endpoint.health.group.live.include=diskSpace", "management.server.port=0",
					"management.endpoint.health.group.live.additional-path=server:healthz",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient(this::testResponse, "local.server.port"));
	}

	@Test
	void groupsAreNotConfiguredWhenHealthEndpointIsNotExposed() {
		this.runner
			.withPropertyValues("spring.jmx.enabled=true", "management.endpoints.web.exposure.exclude=health",
					"management.server.port=0", "management.endpoint.health.group.live.include=diskSpace",
					"management.endpoint.health.group.live.additional-path=server:healthz",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient((client) -> client.get()
				.uri("/healthz")
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectStatus()
				.isNotFound(), "local.server.port"));
	}

	@Test
	void groupsAreNotConfiguredWhenHealthEndpointIsNotExposedAndCloudFoundryPlatform() {
		this.runner.withPropertyValues("spring.jmx.enabled=true", "management.endpoints.web.exposure.exclude=health",
				"spring.main.cloud-platform=cloud_foundry", "management.endpoint.health.group.live.include=diskSpace",
				"management.endpoint.health.group.live.additional-path=server:healthz",
				"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient((client) -> client.get()
				.uri("/healthz")
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectStatus()
				.isNotFound(), "local.server.port"));
	}

	@Test
	void groupsAreNotConfiguredWhenHealthEndpointIsNotExposedWithDifferentManagementPortAndCloudFoundryPlatform() {
		this.runner
			.withPropertyValues("spring.jmx.enabled=true", "management.endpoints.web.exposure.exclude=health",
					"spring.main.cloud-platform=cloud_foundry", "management.server.port=0",
					"management.endpoint.health.group.live.include=diskSpace",
					"management.endpoint.health.group.live.additional-path=server:healthz",
					"management.endpoint.health.group.live.show-components=always")
			.run(withWebTestClient((client) -> client.get()
				.uri("/healthz")
				.accept(MediaType.APPLICATION_JSON)
				.exchange()
				.expectStatus()
				.isNotFound(), "local.server.port"));
	}

	private void testResponse(WebTestClient client) {
		testResponses(client, "/healthz");
	}

	private void testResponses(WebTestClient client, String... paths) {
		for (String path : paths) {
			assertThatNoException().as(path)
				.isThrownBy(() -> client.get()
					.uri(path)
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus()
					.isOk()
					.expectBody()
					.jsonPath("status")
					.isEqualTo("UP")
					.jsonPath("components.diskSpace")
					.exists());
		}
	}

	private ContextConsumer<A> withWebTestClient(Consumer<WebTestClient> consumer, String property) {
		return (context) -> {
			String port = context.getEnvironment().getProperty(property);
			WebTestClient client = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
			consumer.accept(client);
		};
	}

}
