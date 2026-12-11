/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc.docker.compose;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Postgres environment details.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Scott Frederick
 * @author Sidmar Theodoro
 * @author He Zean
 * @author MyungJoo Song
 */
class PostgresEnvironment {

	private static final String[] USERNAME_KEYS = { "POSTGRES_USER", "POSTGRESQL_USER", "POSTGRESQL_USERNAME" };

	private static final String DEFAULT_USERNAME = "postgres";

	private static final String[] DATABASE_KEYS = { "POSTGRES_DB", "POSTGRESQL_DB", "POSTGRESQL_DATABASE" };

	private final String username;

	private final @Nullable String password;

	private final String database;

	PostgresEnvironment(Map<String, @Nullable String> env) {
		Assert.state(!env.containsKey("POSTGRES_USER_FILE"), "POSTGRES_USER_FILE is not supported");
		Assert.state(!env.containsKey("POSTGRES_PASSWORD_FILE"), "POSTGRES_PASSWORD_FILE is not supported");
		Assert.state(!env.containsKey("POSTGRES_DB_FILE"), "POSTGRES_DB_FILE is not supported");
		this.username = extract(env, USERNAME_KEYS, DEFAULT_USERNAME);
		this.password = extractPassword(env);
		this.database = extract(env, DATABASE_KEYS, this.username);
	}

	private String extract(Map<String, @Nullable String> env, String[] keys, String defaultValue) {
		for (String key : keys) {
			String value = env.get(key);
			if (value != null) {
				return value;
			}
		}
		return defaultValue;
	}

	private @Nullable String extractPassword(Map<String, @Nullable String> env) {
		if (isUsingTrustHostAuthMethod(env)) {
			return null;
		}
		String password = env.getOrDefault("POSTGRES_PASSWORD", env.get("POSTGRESQL_PASSWORD"));
		boolean allowEmpty = env.containsKey("ALLOW_EMPTY_PASSWORD");
		Assert.state(allowEmpty || StringUtils.hasLength(password), "No PostgreSQL password found");
		return (password != null) ? password : "";
	}

	private boolean isUsingTrustHostAuthMethod(Map<String, @Nullable String> env) {
		String hostAuthMethod = env.get("POSTGRES_HOST_AUTH_METHOD");
		return "trust".equals(hostAuthMethod);
	}

	String getUsername() {
		return this.username;
	}

	@Nullable String getPassword() {
		return this.password;
	}

	String getDatabase() {
		return this.database;
	}

}
