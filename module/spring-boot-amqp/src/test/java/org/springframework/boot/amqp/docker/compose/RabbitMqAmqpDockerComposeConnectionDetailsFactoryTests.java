/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.docker.compose;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.docker.compose.core.RunningService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link RabbitMqAmqpDockerComposeConnectionDetailsFactory}.
 *
 * @author Stephane Nicoll
 */
class RabbitMqAmqpDockerComposeConnectionDetailsFactoryTests {

	@Test
	void getUsernameWhenNoRabbitMqDefaultUser() {
		AmqpEnvironment environment = getAmqpEnvironment(Collections.emptyMap());
		assertThat(environment.getUsername()).isNull();
	}

	@Test
	void getUsernameWhenHasRabbitMqDefaultUser() {
		AmqpEnvironment environment = getAmqpEnvironment(Map.of("RABBITMQ_DEFAULT_USER", "me"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getUsernameWhenHasRabbitMqUsername() {
		AmqpEnvironment environment = getAmqpEnvironment(Map.of("RABBITMQ_USERNAME", "me"));
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	@Test
	void getPasswordWhenNoRabbitMqDefaultPass() {
		AmqpEnvironment environment = getAmqpEnvironment(Collections.emptyMap());
		assertThat(environment.getPassword()).isNull();
	}

	@Test
	void getPasswordWhenHasRabbitMqDefaultPass() {
		AmqpEnvironment environment = getAmqpEnvironment(Map.of("RABBITMQ_DEFAULT_PASS", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getPasswordWhenHasRabbitMqPassword() {
		AmqpEnvironment environment = getAmqpEnvironment(Map.of("RABBITMQ_PASSWORD", "secret"));
		assertThat(environment.getPassword()).isEqualTo("secret");
	}

	@Test
	void getUsernameWhenRabbitmqDefaultUserHasNoValue() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_USER", null);
		AmqpEnvironment environment = getAmqpEnvironment(env);
		assertThat(environment.getUsername()).isNull();
	}

	@Test
	void getPasswordWhenRabbitmqDefaultPassHasNoValue() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_PASS", null);
		AmqpEnvironment environment = getAmqpEnvironment(env);
		assertThat(environment.getPassword()).isNull();
	}

	@Test
	void getUsernameWhenRabbitmqDefaultUserHasNoValueAndHasRabbitmqUsername() {
		Map<String, @Nullable String> env = new HashMap<>();
		env.put("RABBITMQ_DEFAULT_USER", null);
		env.put("RABBITMQ_USERNAME", "me");
		AmqpEnvironment environment = getAmqpEnvironment(env);
		assertThat(environment.getUsername()).isEqualTo("me");
	}

	private AmqpEnvironment getAmqpEnvironment(Map<String, @Nullable String> env) {
		RunningService runningService = mock(RunningService.class);
		given(runningService.env()).willReturn(env);
		return new RabbitMqAmqpDockerComposeConnectionDetailsFactory().getAmqpEnvironment(runningService);
	}

}
