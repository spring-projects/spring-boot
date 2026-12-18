/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc.docker.compose;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link PostgresEnvironment}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Scott Frederick
 * @author Sidmar Theodoro
 * @author He Zean
 * @author MyungJoo Song
 */
class PostgresEnvironmentTests {

	@Test
	void createWhenNoPostgresPasswordThrowsException() {
		assertThatIllegalStateException().isThrownBy(() -> new PostgresEnvironment(Collections.emptyMap()))
			.withMessage("No PostgreSQL password found");
	}

	@Test
	void getUsernameWhenNoPostgresUser() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRES_PASSWORD", "secret"));
		assertThat(environment.getUsername()).isEqualTo("postgres");
	}

	@Test
	void getUsernameWhenNoPostgresqlUser() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getUsername()).isEqualTo("postgres");
	}

	@Test
	void getUsernameWhenHasPostgresUser() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRES_USER", "me", "POSTGRES_PASSWORD", "secret"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getUsernameWhenHasPostgresqlUser() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRESQL_USER", "me", "POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getUsernameWhenHasPostgresqlUsername() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRESQL_USERNAME", "me", "POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getPasswordWhenHasPostgresPassword() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRES_PASSWORD", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasPostgresqlPassword() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasTrustHostAuthMethod() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRES_HOST_AUTH_METHOD", "trust"));
		assertThat(environment.getPassword()).isNull();
	}

	@Test
	void getPasswordWhenHasNoPasswordAndAllowEmptyPassword() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("ALLOW_EMPTY_PASSWORD", "yes"));
		assertThat(environment.getPassword()).isEmpty();
	}

	@Test
	void getDatabaseWhenNoPostgresDbOrPostgresUser() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRES_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("postgres");
	}

	@Test
	void getDatabaseWhenNoPostgresqlDbOrPostgresUser() {
		PostgresEnvironment environment = new PostgresEnvironment(Map.of("POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("postgres");
	}

	@Test
	void getDatabaseWhenNoPostgresDbAndPostgresUser() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRES_USER", "me", "POSTGRES_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("me");
	}

	@Test
	void getDatabaseWhenNoPostgresqlDbAndPostgresUser() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRESQL_USER", "me", "POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("me");
	}

	@Test
	void getDatabaseWhenNoPostgresqlDatabaseAndPostgresqlUsername() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRESQL_USERNAME", "me", "POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("me");
	}

	@Test
	void getDatabaseWhenHasPostgresDb() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRES_DB", "db", "POSTGRES_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("db");
	}

	@Test
	void getDatabaseWhenHasPostgresqlDb() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRESQL_DB", "db", "POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("db");
	}

	@Test
	void getDatabaseWhenHasPostgresqlDatabase() {
		PostgresEnvironment environment = new PostgresEnvironment(
				Map.of("POSTGRESQL_DATABASE", "db", "POSTGRESQL_PASSWORD", "secret"));
		assertThat(environment.getDatabase()).isEqualTo("db");
	}

	@Test
	void createWhenHasPostgresPasswordFileThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new PostgresEnvironment(Map.of("POSTGRES_PASSWORD_FILE", "/run/secrets/password")))
			.withMessage("POSTGRES_PASSWORD_FILE is not supported");
	}

	@Test
	void createWhenHasPostgresUserFileThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new PostgresEnvironment(
					Map.of("POSTGRES_USER_FILE", "/run/secrets/user", "POSTGRES_PASSWORD", "secret")))
			.withMessage("POSTGRES_USER_FILE is not supported");
	}

	@Test
	void createWhenHasPostgresDbFileThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new PostgresEnvironment(
					Map.of("POSTGRES_DB_FILE", "/run/secrets/db", "POSTGRES_PASSWORD", "secret")))
			.withMessage("POSTGRES_DB_FILE is not supported");
	}

	@Test
	void createWhenHasTrustHostAuthMethodAndPostgresPasswordFileThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new PostgresEnvironment(
					Map.of("POSTGRES_HOST_AUTH_METHOD", "trust", "POSTGRES_PASSWORD_FILE", "/run/secrets/password")))
			.withMessage("POSTGRES_PASSWORD_FILE is not supported");
	}

	@ParameterizedTest
	@ValueSource(strings = { "POSTGRES_USER_FILE", "POSTGRES_PASSWORD_FILE", "POSTGRES_DB_FILE" })
	void createWhenHasFileVariableAndPlainVariablesThrowsException(String fileVariable) {
		Map<String, @Nullable String> env = new HashMap<>(
				Map.of("POSTGRES_USER", "me", "POSTGRES_PASSWORD", "secret", "POSTGRES_DB", "db"));
		env.put(fileVariable, "/run/secrets/value");
		assertThatIllegalStateException().isThrownBy(() -> new PostgresEnvironment(env))
			.withMessage(fileVariable + " is not supported");
	}

}
