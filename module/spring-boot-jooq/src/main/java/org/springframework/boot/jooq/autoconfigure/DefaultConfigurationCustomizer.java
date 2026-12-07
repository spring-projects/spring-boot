/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jooq.autoconfigure;

import org.jooq.impl.DefaultConfiguration;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link DefaultConfiguration} to fine-tune its auto-configuration.
 *
 * @author Stephane Nicoll
 * @since 4.0.0
 */
@FunctionalInterface
public interface DefaultConfigurationCustomizer {

	/**
	 * Customize the {@link DefaultConfiguration jOOQ Configuration}.
	 * @param configuration the configuration to customize
	 */
	void customize(DefaultConfiguration configuration);

}
