/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc.docker.compose;

import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link MariaDbEnvironment}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Jinseong Hwang
 * @author Scott Frederick
 * @author MyungJoo Song
 */
class MariaDbEnvironmentTests {

	@Test
	void createWhenHasMariadbRandomRootPasswordThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new MariaDbEnvironment(Map.of("MARIADB_RANDOM_ROOT_PASSWORD", "true")))
			.withMessage("MARIADB_RANDOM_ROOT_PASSWORD is not supported without MARIADB_USER and MARIADB_PASSWORD");
	}

	@Test
	void createWhenHasMysqlRandomRootPasswordThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new MariaDbEnvironment(Map.of("MYSQL_RANDOM_ROOT_PASSWORD", "true")))
			.withMessage("MYSQL_RANDOM_ROOT_PASSWORD is not supported without MYSQL_USER and MYSQL_PASSWORD");
	}

	@Test
	void createWhenHasMariadbRandomRootPasswordAndMariadbUserWithoutPasswordThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new MariaDbEnvironment(
					Map.of("MARIADB_RANDOM_ROOT_PASSWORD", "true", "MARIADB_USER", "myself", "MARIADB_DATABASE", "db")))
			.withMessage("MARIADB_RANDOM_ROOT_PASSWORD is not supported without MARIADB_USER and MARIADB_PASSWORD");
	}

	@Test
	void getUsernameAndPasswordWhenHasMariadbRandomRootPasswordAndMariadbUserAndPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(Map.of("MARIADB_RANDOM_ROOT_PASSWORD", "true",
				"MARIADB_USER", "myself", "MARIADB_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getUsername()).isEqualTo("myself");
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getUsernameAndPasswordWhenHasMysqlRandomRootPasswordAndMysqlUserAndPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(Map.of("MYSQL_RANDOM_ROOT_PASSWORD", "true",
				"MYSQL_USER", "myself", "MYSQL_PASSWORD", "secret", "MYSQL_DATABASE", "db"));
		assertThat(environment.getUsername()).isEqualTo("myself");
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void createWhenHasMariadbRootPasswordHashThrowsException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new MariaDbEnvironment(Map.of("MARIADB_ROOT_PASSWORD_HASH", "0FF")))
			.withMessage("MARIADB_ROOT_PASSWORD_HASH is not supported");
	}

	@Test
	void createWhenHasNoPasswordThrowsException() {
		assertThatIllegalStateException().isThrownBy(() -> new MariaDbEnvironment(Collections.emptyMap()))
			.withMessage("No MariaDB password found");
	}

	@Test
	void createWhenHasNoDatabaseThrowsException() {
		assertThatIllegalStateException().isThrownBy(() -> new MariaDbEnvironment(Map.of("MARIADB_PASSWORD", "secret")))
			.withMessage("No MARIADB_DATABASE defined");
	}

	@Test
	void getUsernameWhenHasMariadbUser() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_USER", "myself", "MARIADB_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getUsername()).isEqualTo("myself");
	}

	@Test
	void getUsernameWhenHasMysqlUser() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MYSQL_USER", "myself", "MARIADB_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getUsername()).isEqualTo("myself");
	}

	@Test
	void getUsernameWhenHasMariadbUserAndMysqlUser() {
		MariaDbEnvironment environment = new MariaDbEnvironment(Map.of("MARIADB_USER", "myself", "MYSQL_USER", "me",
				"MARIADB_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getUsername()).isEqualTo("myself");
	}

	@Test
	void getUsernameWhenHasNoMariadbUserOrMysqlUser() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getUsername()).isEqualTo("root");
	}

	@Test
	void getPasswordWhenHasMariadbPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasMysqlPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MYSQL_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasMysqlRootPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MYSQL_ROOT_PASSWORD", "secret", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasMariadbPasswordAndMysqlPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_PASSWORD", "secret", "MYSQL_PASSWORD", "donttell", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasMariadbPasswordAndMysqlRootPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_PASSWORD", "secret", "MYSQL_ROOT_PASSWORD", "donttell", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasNoPasswordAndAllowEmptyPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("ALLOW_EMPTY_PASSWORD", "true", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEmpty();
	}

	@Test
	void getPasswordWhenHasNoPasswordAndMariadbAllowEmptyRootPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_ALLOW_EMPTY_ROOT_PASSWORD", "true", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEmpty();
	}

	@Test
	void getPasswordWhenHasNoPasswordAndMysqlAllowEmptyPassword() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MYSQL_ALLOW_EMPTY_PASSWORD", "true", "MARIADB_DATABASE", "db"));
		assertThat(environment.getPassword()).isEmpty();
	}

	@Test
	void getDatabaseWhenHasMariadbDatabase() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_ALLOW_EMPTY_ROOT_PASSWORD", "true", "MARIADB_DATABASE", "db"));
		assertThat(environment.getDatabase()).isEqualTo("db");
	}

	@Test
	void getDatabaseWhenHasMysqlDatabase() {
		MariaDbEnvironment environment = new MariaDbEnvironment(
				Map.of("MARIADB_ALLOW_EMPTY_ROOT_PASSWORD", "true", "MYSQL_DATABASE", "db"));
		assertThat(environment.getDatabase()).isEqualTo("db");
	}

	@Test
	void getDatabaseWhenHasMariadbAndMysqlDatabase() {
		MariaDbEnvironment environment = new MariaDbEnvironment(Map.of("MARIADB_ALLOW_EMPTY_ROOT_PASSWORD", "true",
				"MARIADB_DATABASE", "db", "MYSQL_DATABASE", "otherdb"));
		assertThat(environment.getDatabase()).isEqualTo("db");
	}

	@ParameterizedTest
	@ValueSource(strings = { "MARIADB_DATABASE_FILE", "MARIADB_PASSWORD_FILE", "MARIADB_ROOT_PASSWORD_FILE",
			"MARIADB_USER_FILE", "MYSQL_DATABASE_FILE", "MYSQL_PASSWORD_FILE", "MYSQL_ROOT_PASSWORD_FILE",
			"MYSQL_USER_FILE" })
	void createWhenHasFileEnvironmentVariableThrowsException(String variable) {
		assertThatIllegalStateException().isThrownBy(() -> new MariaDbEnvironment(Map.of(variable, "bad")))
			.withMessage("%s is not supported".formatted(variable));
	}

}
