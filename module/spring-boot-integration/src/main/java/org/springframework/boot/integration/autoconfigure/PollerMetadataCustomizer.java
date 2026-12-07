/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.integration.autoconfigure;

import org.springframework.integration.scheduling.PollerMetadata;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link PollerMetadata} to fine-tune its auto-configuration.
 *
 * @author Yanming Zhou
 * @since 4.0.0
 */
@FunctionalInterface
public interface PollerMetadataCustomizer {

	/**
	 * Customize the {@link PollerMetadata}.
	 * @param pollerMetadata the {@code PollerMetadata} to customize
	 */
	void customize(PollerMetadata pollerMetadata);

}
