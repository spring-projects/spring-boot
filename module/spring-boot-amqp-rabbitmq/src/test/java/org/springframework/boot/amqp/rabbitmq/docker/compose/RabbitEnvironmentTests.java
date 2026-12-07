/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.rabbitmq.docker.compose;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link RabbitEnvironment}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Scott Frederick
 */
class RabbitEnvironmentTests {

	@Test
	void getUsernameWhenNoRabbitmqDefaultUser() {
		RabbitEnvironment environment = new RabbitEnvironment(Collections.emptyMap());
		assertThat(environment.getUsername()).isNull();
	}

	@Test
	void getUsernameWhenHasRabbitmqDefaultUser() {
		RabbitEnvironment environment = new RabbitEnvironment(Map.of("RABBITMQ_DEFAULT_USER", "me"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getUsernameWhenHasRabbitmqUsername() {
		RabbitEnvironment environment = new RabbitEnvironment(Map.of("RABBITMQ_USERNAME", "me"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getPasswordWhenNoRabbitmqDefaultPass() {
		RabbitEnvironment environment = new RabbitEnvironment(Collections.emptyMap());
		assertThat(environment.getPassword()).isNull();
	}

	@Test
	void getPasswordWhenHasRabbitmqDefaultPass() {
		RabbitEnvironment environment = new RabbitEnvironment(Map.of("RABBITMQ_DEFAULT_PASS", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasRabbitmqPassword() {
		RabbitEnvironment environment = new RabbitEnvironment(Map.of("RABBITMQ_PASSWORD", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getUsernameWhenRabbitmqDefaultUserHasNoValue() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_USER", null);
		RabbitEnvironment environment = new RabbitEnvironment(env);
		assertThat(environment.getUsername()).isNull();
	}

	@Test
	void getPasswordWhenRabbitmqDefaultPassHasNoValue() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_PASS", null);
		RabbitEnvironment environment = new RabbitEnvironment(env);
		assertThat(environment.getPassword()).isNull();
	}

	@Test
	void getUsernameWhenRabbitmqDefaultUserHasNoValueAndHasRabbitmqUsername() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_USER", null);
		env.put("RABBITMQ_USERNAME", "me");
		RabbitEnvironment environment = new RabbitEnvironment(env);
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getVirtualHostWhenNoRabbitmqDefaultVhost() {
		RabbitEnvironment environment = new RabbitEnvironment(Collections.emptyMap());
		assertThat(environment.getVirtualHost()).isEqualTo("/");
	}

	@Test
	void getVirtualHostWhenHasRabbitmqDefaultVhost() {
		RabbitEnvironment environment = new RabbitEnvironment(Map.of("RABBITMQ_DEFAULT_VHOST", "app"));
		assertThat(environment.getVirtualHost()).isEqualTo("app");
	}

	@Test
	void getVirtualHostWhenHasRabbitmqVhost() {
		RabbitEnvironment environment = new RabbitEnvironment(Map.of("RABBITMQ_VHOST", "app"));
		assertThat(environment.getVirtualHost()).isEqualTo("app");
	}

	@Test
	void getVirtualHostWhenRabbitmqDefaultVhostHasNoValue() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_VHOST", null);
		RabbitEnvironment environment = new RabbitEnvironment(env);
		assertThat(environment.getVirtualHost()).isEqualTo("/");
	}

}
