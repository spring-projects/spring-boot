/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint.jmx.annotation;

import org.springframework.boot.actuate.endpoint.EndpointFilter;
import org.springframework.boot.actuate.endpoint.annotation.DiscovererEndpointFilter;

/**
 * {@link EndpointFilter} for endpoints discovered by {@link JmxEndpointDiscoverer}.
 *
 * @author Phillip Webb
 */
class JmxEndpointFilter extends DiscovererEndpointFilter {

	JmxEndpointFilter() {
		super(JmxEndpointDiscoverer.class);
	}

}
