/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.service.connection;

import java.util.Map;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.docker.compose.core.ImageReference;
import org.springframework.boot.docker.compose.core.RunningService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ConnectionNamePredicate}.
 *
 * @author Phillip Webb
 * @author Yanming Zhou
 */
class ConnectionNamePredicateTests {

	@Test
	void official() {
		assertThat(predicateOf("elasticsearch")).accepts(sourceOf("elasticsearch"));
		assertThat(predicateOf("elasticsearch")).accepts(sourceOf("library/elasticsearch"));
		assertThat(predicateOf("elasticsearch")).accepts(sourceOf("docker.io/library/elasticsearch"));
		assertThat(predicateOf("elasticsearch")).accepts(sourceOf("docker.io/elasticsearch"));
		assertThat(predicateOf("elasticsearch")).accepts(sourceOf("docker.io/elasticsearch:latest"));
		assertThat(predicateOf("elasticsearch")).rejects(sourceOf("redis"));
		assertThat(predicateOf("elasticsearch")).rejects(sourceOf("library/redis"));
		assertThat(predicateOf("elasticsearch")).rejects(sourceOf("docker.io/library/redis"));
		assertThat(predicateOf("elasticsearch")).rejects(sourceOf("docker.io/redis"));
		assertThat(predicateOf("elasticsearch")).rejects(sourceOf("docker.io/redis"));
		assertThat(predicateOf("zipkin")).rejects(sourceOf("openzipkin/zipkin"));
	}

	@Test
	void organization() {
		assertThat(predicateOf("openzipkin/zipkin")).accepts(sourceOf("openzipkin/zipkin"));
		assertThat(predicateOf("openzipkin/zipkin")).accepts(sourceOf("openzipkin/zipkin:latest"));
		assertThat(predicateOf("openzipkin/zipkin")).rejects(sourceOf("openzipkin/zapkin"));
		assertThat(predicateOf("openzipkin/zipkin")).rejects(sourceOf("zipkin"));
	}

	@Test
	void customDomain() {
		assertThat(predicateOf("redis")).accepts(sourceOf("internalhost:8080/redis"));
		assertThat(predicateOf("redis")).accepts(sourceOf("internalhost:8080/library/redis"));
		assertThat(predicateOf("redis")).accepts(sourceOf("myhost.com/redis"));
		assertThat(predicateOf("redis")).accepts(sourceOf("myhost.com/library/redis"));
		assertThat(predicateOf("redis")).accepts(sourceOf("myhost.com:8080/library/redis"));
		assertThat(predicateOf("redis")).accepts(sourceOf("docker.my-company.com/library/redis:latest"));
		assertThat(predicateOf("openzipkin/zipkin")).rejects(sourceOf("myhost.com:8080/zipkin"));
		assertThat(predicateOf("openzipkin/zipkin")).rejects(sourceOf("myhost.com:8080/library/zipkin"));
		assertThat(predicateOf("openzipkin/zipkin")).accepts(sourceOf("myhost.com:8080/openzipkin/zipkin"));
		assertThat(predicateOf("postgres")).accepts(sourceOf("docker.my-company.com/postgres:latest"));
	}

	@Test
	void labeled() {
		assertThat(predicateOf("redis")).accepts(sourceOf("internalhost:8080/myredis", "redis"));
		assertThat(predicateOf("redis")).accepts(sourceOf("internalhost:8080/myredis", "library/redis"));
		assertThat(predicateOf("openzipkin/zipkin"))
			.accepts(sourceOf("internalhost:8080/libs/libs/mzipkin", "openzipkin/zipkin"));
	}

	@Test
	void multiple() {
		assertThat(predicateOf("elasticsearch1", "elasticsearch2")).accepts(sourceOf("elasticsearch1"))
			.accepts(sourceOf("elasticsearch2"));

	}

	private Predicate<DockerComposeConnectionSource> predicateOf(String... required) {
		return new ConnectionNamePredicate(required);
	}

	private DockerComposeConnectionSource sourceOf(String connectionName) {
		return sourceOf(connectionName, null);
	}

	private DockerComposeConnectionSource sourceOf(String connectionName, @Nullable String label) {
		DockerComposeConnectionSource source = mock(DockerComposeConnectionSource.class);
		RunningService runningService = mock(RunningService.class);
		given(source.getRunningService()).willReturn(runningService);
		given(runningService.image()).willReturn(ImageReference.of(connectionName));
		if (label != null) {
			given(runningService.labels()).willReturn(Map.of("org.springframework.boot.service-connection", label));
		}
		return source;
	}

}
