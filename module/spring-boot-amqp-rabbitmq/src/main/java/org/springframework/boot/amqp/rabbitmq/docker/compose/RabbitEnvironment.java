/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.amqp.rabbitmq.docker.compose;

import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

/**
 * RabbitMQ environment details.
 *
 * @author Eddú Meléndez
 */
class RabbitEnvironment {

	private final @Nullable String username;

	private final @Nullable String password;

	private final String virtualHost;

	RabbitEnvironment(Map<String, @Nullable String> env) {
		this.username = extract(env, "RABBITMQ_DEFAULT_USER", "RABBITMQ_USERNAME");
		this.password = extract(env, "RABBITMQ_DEFAULT_PASS", "RABBITMQ_PASSWORD");
		this.virtualHost = Objects.requireNonNullElse(extract(env, "RABBITMQ_DEFAULT_VHOST", "RABBITMQ_VHOST"), "/");
	}

	private static @Nullable String extract(Map<String, @Nullable String> env, String key, String fallbackKey) {
		String value = env.get(key);
		return (value != null) ? value : env.get(fallbackKey);
	}

	@Nullable String getUsername() {
		return this.username;
	}

	@Nullable String getPassword() {
		return this.password;
	}

	String getVirtualHost() {
		return this.virtualHost;
	}

}
