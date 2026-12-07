/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.FactoryBean;

public class EarlyInitFactoryBean implements FactoryBean<String> {

	private @Nullable String propertyFromConfig;

	public void setPropertyFromConfig(String propertyFromConfig) {
		this.propertyFromConfig = propertyFromConfig;
	}

	@Override
	public boolean isSingleton() {
		return true;
	}

	@Override
	public @Nullable Class<?> getObjectType() {
		return null;
	}

	@Override
	public @Nullable String getObject() throws Exception {
		return this.propertyFromConfig;
	}

}
