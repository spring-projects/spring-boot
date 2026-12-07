/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import org.springframework.util.CollectionUtils;

/**
 * Parses and provides access to docker {@code env} data.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class DockerEnv {

	private final Map<String, @Nullable String> map;

	/**
	 * Create a new {@link DockerEnv} instance.
	 * @param env a list of env entries in the form {@code name=value} or {@code name}.
	 */
	DockerEnv(@Nullable List<String> env) {
		this.map = parse(env);
	}

	private Map<String, @Nullable String> parse(@Nullable List<String> env) {
		if (CollectionUtils.isEmpty(env)) {
			return Collections.emptyMap();
		}
		Map<String, @Nullable String> result = new LinkedHashMap<>();
		env.stream().map(this::parseEntry).forEach((entry) -> result.put(entry.key(), entry.value()));
		return Collections.unmodifiableMap(result);
	}

	private Entry parseEntry(String entry) {
		int index = entry.indexOf('=');
		if (index != -1) {
			String key = entry.substring(0, index);
			String value = entry.substring(index + 1);
			return new Entry(key, value);
		}
		return new Entry(entry, null);
	}

	/**
	 * Return the env as a {@link Map}.
	 * @return the env as a map
	 */
	Map<String, @Nullable String> asMap() {
		return this.map;
	}

	private record Entry(String key, @Nullable String value) {

	}

}
