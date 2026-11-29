/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.data.redis.docker.compose;

import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Redis environment details.
 *
 * @author Shakil Ur Rehman
 */
class RedisEnvironment {

	private final @Nullable String username;

	private final @Nullable String password;

	private final int database;

	RedisEnvironment(Map<String, @Nullable String> env) {
		this.username = extract(env, "REDIS_USER", "REDIS_USERNAME");
		this.password = extract(env, "REDIS_PASSWORD", "REDISCLI_AUTH");
		this.database = extractDatabase(env);
	}

	private static @Nullable String extract(Map<String, @Nullable String> env, String key, String fallbackKey) {
		String value = env.get(key);
		return (value != null) ? value : env.get(fallbackKey);
	}

	private static int extractDatabase(Map<String, @Nullable String> env) {
		String value = extract(env, "REDIS_DATABASE", "REDIS_DB");
		if (value != null) {
			try {
				int database = Integer.parseInt(value);
				return (database >= 0) ? database : 0;
			}
			catch (NumberFormatException ex) {
				// Ignore
			}
		}
		return 0;
	}

	@Nullable String getUsername() {
		return this.username;
	}

	@Nullable String getPassword() {
		return this.password;
	}

	int getDatabase() {
		return this.database;
	}

}
