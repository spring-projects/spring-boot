/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.actuator.extension;

import org.springframework.boot.actuate.autoconfigure.endpoint.expose.IncludeExcludeEndpointFilter;
import org.springframework.boot.actuate.endpoint.web.ExposableWebEndpoint;
import org.springframework.core.env.Environment;

class MyExtensionEndpointFilter extends IncludeExcludeEndpointFilter<ExposableWebEndpoint> {

	static final String PROPERTY_PREFIX = "management.endpoints.myextension.exposure";

	MyExtensionEndpointFilter(Environment environment) {
		super(ExposableWebEndpoint.class, environment, PROPERTY_PREFIX, "*");
	}

}
