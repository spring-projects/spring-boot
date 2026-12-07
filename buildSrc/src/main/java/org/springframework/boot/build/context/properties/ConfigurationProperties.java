/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.context.properties;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import tools.jackson.databind.json.JsonMapper;

/**
 * Configuration properties read from one or more
 * {@code META-INF/spring-configuration-metadata.json} files.
 *
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
final class ConfigurationProperties {

	private final Map<String, ConfigurationProperty> byName;

	private ConfigurationProperties(List<ConfigurationProperty> properties) {
		Map<String, ConfigurationProperty> byName = new LinkedHashMap<>();
		for (ConfigurationProperty property : properties) {
			byName.put(property.getName(), property);
		}
		this.byName = Collections.unmodifiableMap(byName);
	}

	ConfigurationProperty get(String propertyName) {
		return this.byName.get(propertyName);
	}

	Stream<ConfigurationProperty> stream() {
		return this.byName.values().stream();
	}

	@SuppressWarnings("unchecked")
	static ConfigurationProperties fromFiles(Iterable<File> files) {
		JsonMapper jsonMapper = new JsonMapper();
		List<ConfigurationProperty> properties = new ArrayList<>();
		for (File file : files) {
			Map<String, Object> json = jsonMapper.readValue(file, Map.class);
			for (Map<String, Object> property : (List<Map<String, Object>>) json.get("properties")) {
				properties.add(ConfigurationProperty.fromJsonProperties(property));
			}
		}
		return new ConfigurationProperties(properties);
	}

}
