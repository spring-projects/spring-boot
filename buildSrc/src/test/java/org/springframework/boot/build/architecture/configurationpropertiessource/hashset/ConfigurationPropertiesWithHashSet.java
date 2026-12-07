/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.configurationpropertiessource.hashset;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.build.architecture.annotations.TestConfigurationPropertiesSource;

/**
 * Test {@link TestConfigurationPropertiesSource} using {@link HashSet}.
 *
 * @author Stephane Nicoll
 */
@TestConfigurationPropertiesSource
public class ConfigurationPropertiesWithHashSet {

	private Set<String> items = new HashSet<>();

	public Set<String> getItems() {
		return this.items;
	}

	public void setItems(Set<String> items) {
		this.items = items;
	}

}
