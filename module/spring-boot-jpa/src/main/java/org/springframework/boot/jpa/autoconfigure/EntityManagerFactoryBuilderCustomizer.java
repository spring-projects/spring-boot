/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jpa.autoconfigure;

import org.springframework.boot.jpa.EntityManagerFactoryBuilder;

/**
 * Callback interface that can be used to customize the
 * {@link EntityManagerFactoryBuilder} to fine-tune its auto-configuration.
 *
 * @author Andy Wilkinson
 * @since 4.0.0
 */
@FunctionalInterface
public interface EntityManagerFactoryBuilderCustomizer {

	/**
	 * Customize the given {@code builder}.
	 * @param builder the builder to customize
	 */
	void customize(EntityManagerFactoryBuilder builder);

}
