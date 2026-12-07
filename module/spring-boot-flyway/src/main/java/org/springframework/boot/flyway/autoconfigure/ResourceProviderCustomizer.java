/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.flyway.autoconfigure;

import org.flywaydb.core.api.configuration.FluentConfiguration;

/**
 * A Flyway customizer which gets replaced with
 * {@link NativeImageResourceProviderCustomizer} when running in a native image.
 *
 * @author Moritz Halbritter
 */
class ResourceProviderCustomizer {

	void customize(FluentConfiguration configuration) {
	}

}
