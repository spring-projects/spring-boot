/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.core;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.boot.docker.compose.core.DockerCliCommand.ComposeVersion;
import org.springframework.boot.docker.compose.core.DockerCliCommand.None;
import org.springframework.boot.logging.LogLevel;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link DockerCliCommand}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class DockerCliCommandTests {

	private static final ComposeVersion COMPOSE_VERSION = ComposeVersion.of("2.31.0");

	@Test
	void context() {
		DockerCliCommand<?> command = new DockerCliCommand.Context();
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("context", "ls", "--format={{ json . }}");
		assertThat(command.convert("[]")).isInstanceOf(List.class);
	}

	@Test
	void inspect() {
		DockerCliCommand<?> command = new DockerCliCommand.Inspect(List.of("123", "345"));
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("inspect", "--format={{ json . }}", "123",
				"345");
		assertThat(command.convert("[]")).isInstanceOf(List.class);
	}

	@Test
	void composeConfig() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposeConfig();
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("config", "--format=json");
		assertThat(command.convert("{}")).isInstanceOf(DockerCliComposeConfigResponse.class);
	}

	@Test
	void composePs() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposePs();
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("ps", "--orphans=false", "--format=json");
		assertThat(command.convert("[]")).isInstanceOf(List.class);
	}

	@Test
	void composePsWhenLessThanV224() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposePs();
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getCommand(ComposeVersion.of("2.23"))).containsExactly("ps", "--format=json");
		assertThat(command.convert("[]")).isInstanceOf(List.class);
	}

	@Test
	void composeUp() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposeUp(LogLevel.INFO, List.of("--renew-anon-volumes"));
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getLogLevel()).isEqualTo(LogLevel.INFO);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("up", "--no-color", "--detach", "--wait",
				"--renew-anon-volumes");
		assertThat(command.convert("[]")).isSameAs(None.INSTANCE);
	}

	@Test
	void composeDown() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposeDown(Duration.ofSeconds(1),
				List.of("--remove-orphans"));
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("down", "--timeout", "1", "--remove-orphans");
		assertThat(command.convert("[]")).isSameAs(None.INSTANCE);
	}

	@Test
	void composeStart() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposeStart(LogLevel.INFO, List.of("--dry-run"));
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getLogLevel()).isEqualTo(LogLevel.INFO);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("start", "--dry-run");
		assertThat(command.convert("[]")).isSameAs(None.INSTANCE);
	}

	@Test
	void composeStop() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposeStop(Duration.ofSeconds(1), List.of("--dry-run"));
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("stop", "--timeout", "1", "--dry-run");
		assertThat(command.convert("[]")).isSameAs(None.INSTANCE);
	}

	@Test
	void composeVersionTests() {
		ComposeVersion version = ComposeVersion.of("2.31.0-desktop");
		assertThat(version.major()).isEqualTo(2);
		assertThat(version.minor()).isEqualTo(31);
		assertThat(version.isLessThan(1, 0)).isFalse();
		assertThat(version.isLessThan(2, 0)).isFalse();
		assertThat(version.isLessThan(2, 31)).isFalse();
		assertThat(version.isLessThan(2, 32)).isTrue();
		assertThat(version.isLessThan(3, 0)).isTrue();
		ComposeVersion versionWithPrefix = ComposeVersion.of("v2.31.0-desktop");
		assertThat(versionWithPrefix.major()).isEqualTo(2);
		assertThat(versionWithPrefix.minor()).isEqualTo(31);
	}

	@Test
	void composeLogs() {
		DockerCliCommand<?> command = new DockerCliCommand.ComposeLogs();
		assertThat(command.getType()).isEqualTo(DockerCliCommand.Type.DOCKER_COMPOSE);
		assertThat(command.getCommand(COMPOSE_VERSION)).containsExactly("logs");
		assertThat(command.convert("""
				multi
				line
				logs""")).isEqualTo("""
				multi
				line
				logs""");
	}

}
