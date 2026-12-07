/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jersey.autoconfigure;

import org.glassfish.jersey.server.ResourceConfig;

/**
 * Callback interface that can be implemented by beans wishing to customize Jersey's
 * {@link ResourceConfig} before it is used.
 *
 * @author Eddú Meléndez
 * @since 4.0.0
 */
@FunctionalInterface
public interface ResourceConfigCustomizer {

	/**
	 * Customize the resource config.
	 * @param config the {@link ResourceConfig} to customize
	 */
	void customize(ResourceConfig config);

}
