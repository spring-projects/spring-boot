/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build;

import java.util.Properties;

import org.gradle.api.Task;
import org.gradle.api.internal.PropertiesTransformer;
import org.gradle.plugins.ide.api.PropertiesGeneratorTask;

import org.springframework.boot.build.EclipseSynchronizeResourceSettings.Configuration;

/**
 * {@link Task} to synchronize Eclipse resource settings.
 *
 * @author Phillip Webb
 */
public abstract class EclipseSynchronizeResourceSettings extends PropertiesGeneratorTask<Configuration> {

	@Override
	protected Configuration create() {
		return new Configuration(getTransformer());
	}

	@Override
	protected void configure(Configuration configuration) {
	}

	public static class Configuration extends EmptyPropertiesPersistableConfigurationObject {

		Configuration(PropertiesTransformer transformer) {
			super(transformer);
		}

		@Override
		protected void store(Properties properties) {
			properties.put("encoding/<project>", "UTF-8");
		}

	}

}
