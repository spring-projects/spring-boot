/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.validation.autoconfigure;

import jakarta.validation.Configuration;

/**
 * Callback interface that can be used to customize {@link Configuration}.
 *
 * @author Dang Zhicairang
 * @since 4.0.0
 */
@FunctionalInterface
public interface ValidationConfigurationCustomizer {

	/**
	 * Customize the given {@code configuration}.
	 * @param configuration the configuration to customize
	 */
	void customize(Configuration<?> configuration);

}
