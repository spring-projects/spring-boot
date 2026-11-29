/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.data.redis.docker.compose;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link RedisEnvironment}.
 *
 * @author Shakil Ur Rehman
 */
class RedisEnvironmentTests {

	@Test
	void getUsernameWhenNoRedisUser() {
		RedisEnvironment environment = new RedisEnvironment(Collections.emptyMap());
		assertThat(environment.getUsername()).isNull();
	}

	@Test
	void getUsernameWhenHasRedisUser() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_USER", "admin"));
		assertThat(environment.getUsername()).isEqualTo("admin");
	}

	@Test
	void getUsernameWhenHasRedisUsername() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_USERNAME", "admin"));
		assertThat(environment.getUsername()).isEqualTo("admin");
	}

	@Test
	void getUsernameWhenRedisUserHasNoValueAndHasRedisUsername() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("REDIS_USER", null);
		env.put("REDIS_USERNAME", "admin");
		RedisEnvironment environment = new RedisEnvironment(env);
		assertThat(environment.getUsername()).isEqualTo("admin");
	}

	@Test
	void getPasswordWhenNoRedisPassword() {
		RedisEnvironment environment = new RedisEnvironment(Collections.emptyMap());
		assertThat(environment.getPassword()).isNull();
	}

	@Test
	void getPasswordWhenHasRedisPassword() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_PASSWORD", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasRedisCliAuth() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDISCLI_AUTH", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenRedisPasswordHasNoValueAndHasRedisCliAuth() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("REDIS_PASSWORD", null);
		env.put("REDISCLI_AUTH", "secret");
		RedisEnvironment environment = new RedisEnvironment(env);
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getDatabaseWhenNoRedisDatabase() {
		RedisEnvironment environment = new RedisEnvironment(Collections.emptyMap());
		assertThat(environment.getDatabase()).isEqualTo(0);
	}

	@Test
	void getDatabaseWhenHasRedisDatabase() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_DATABASE", "2"));
		assertThat(environment.getDatabase()).isEqualTo(2);
	}

	@Test
	void getDatabaseWhenHasRedisDb() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_DB", "3"));
		assertThat(environment.getDatabase()).isEqualTo(3);
	}

	@Test
	void getDatabaseWhenInvalidValue() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_DATABASE", "invalid"));
		assertThat(environment.getDatabase()).isEqualTo(0);
	}

	@Test
	void getDatabaseWhenNegativeValue() {
		RedisEnvironment environment = new RedisEnvironment(Map.of("REDIS_DATABASE", "-1"));
		assertThat(environment.getDatabase()).isEqualTo(0);
	}

}
