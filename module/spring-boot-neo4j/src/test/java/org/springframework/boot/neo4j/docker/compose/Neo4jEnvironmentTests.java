/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.neo4j.docker.compose;

import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.neo4j.driver.AuthTokens;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link Neo4jEnvironment}.
 *
 * @author Andy Wilkinson
 * @author Scott Frederick
 * @author MyungJoo Song
 */
class Neo4jEnvironmentTests {

	@Test
	void whenNeo4jAuthAndPasswordAreNullThenAuthTokenIsNull() {
		Neo4jEnvironment environment = new Neo4jEnvironment(Collections.emptyMap());
		assertThat(environment.getAuthToken()).isNull();
	}

	@Test
	void whenNeo4jAuthIsNoneThenAuthTokenIsNone() {
		Neo4jEnvironment environment = new Neo4jEnvironment(Map.of("NEO4J_AUTH", "none"));
		assertThat(environment.getAuthToken()).isEqualTo(AuthTokens.none());
	}

	@Test
	void whenNeo4jAuthIsNeo4jSlashPasswordThenAuthTokenIsBasic() {
		Neo4jEnvironment environment = new Neo4jEnvironment(Map.of("NEO4J_AUTH", "neo4j/custom-password"));
		assertThat(environment.getAuthToken()).isEqualTo(AuthTokens.basic("neo4j", "custom-password"));
	}

	@Test
	void whenNeo4jAuthIsNeitherNoneNorNeo4jSlashPasswordEnvironmentCreationThrows() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new Neo4jEnvironment(Map.of("NEO4J_AUTH", "graphdb/custom-password")));
	}

	@Test
	void whenNeo4jPasswordIsProvidedThenAuthTokenIsBasic() {
		Neo4jEnvironment environment = new Neo4jEnvironment(Map.of("NEO4J_PASSWORD", "custom-password"));
		assertThat(environment.getAuthToken()).isEqualTo(AuthTokens.basic("neo4j", "custom-password"));
	}

	@Test
	void whenNeo4jAuthFileIsSetThenThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new Neo4jEnvironment(Map.of("NEO4J_AUTH_FILE", "/run/secrets/auth")))
			.withMessage("NEO4J_AUTH_FILE is not supported");
	}

	@ParameterizedTest
	@ValueSource(strings = { "none", "neo4j/custom-password" })
	void whenNeo4jAuthFileAndAuthAreSetThenThrowsException(String auth) {
		assertThatIllegalStateException()
			.isThrownBy(() -> new Neo4jEnvironment(Map.of("NEO4J_AUTH", auth, "NEO4J_AUTH_FILE", "/run/secrets/auth")))
			.withMessage("NEO4J_AUTH_FILE is not supported");
	}

	@Test
	void whenNeo4jAuthFileAndPasswordAreSetThenThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new Neo4jEnvironment(
					Map.of("NEO4J_PASSWORD", "custom-password", "NEO4J_AUTH_FILE", "/run/secrets/auth")))
			.withMessage("NEO4J_AUTH_FILE is not supported");
	}

}
