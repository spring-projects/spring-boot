/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jersey.autoconfigure.actuate.web;

import org.glassfish.jersey.server.ResourceConfig;

/**
 * Callback interface that can be implemented by beans wishing to customize Jersey's
 * {@link ResourceConfig} in the management context before it is used.
 *
 * @author Andy Wilkinson
 * @since 4.0.0
 */
public interface ManagementContextResourceConfigCustomizer {

	/**
	 * Customize the resource config.
	 * @param config the {@link ResourceConfig} to customize
	 */
	void customize(ResourceConfig config);

}
