/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cloudfoundry.autoconfigure.actuate.endpoint;

import org.springframework.boot.actuate.endpoint.EndpointFilter;
import org.springframework.boot.actuate.endpoint.annotation.DiscovererEndpointFilter;

/**
 * {@link EndpointFilter} for endpoints discovered by
 * {@link CloudFoundryWebEndpointDiscoverer}.
 *
 * @author Madhura Bhave
 */
class CloudFoundryEndpointFilter extends DiscovererEndpointFilter {

	protected CloudFoundryEndpointFilter() {
		super(CloudFoundryWebEndpointDiscoverer.class);
	}

}
