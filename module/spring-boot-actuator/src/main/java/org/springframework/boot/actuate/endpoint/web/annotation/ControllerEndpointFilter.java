/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.web.annotation;

import org.springframework.boot.actuate.endpoint.EndpointFilter;
import org.springframework.boot.actuate.endpoint.annotation.DiscovererEndpointFilter;

/**
 * {@link EndpointFilter} for endpoints discovered by
 * {@link ControllerEndpointDiscoverer}.
 *
 * @author Phillip Webb
 */
@SuppressWarnings("removal")
class ControllerEndpointFilter extends DiscovererEndpointFilter {

	ControllerEndpointFilter() {
		super(ControllerEndpointDiscoverer.class);
	}

}
