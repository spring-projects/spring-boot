/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webflux.actuate.endpoint.web.test;

import java.util.List;

import org.springframework.boot.actuate.endpoint.web.test.WebEndpointInfrastructureProvider;
import org.springframework.boot.actuate.endpoint.web.test.WebEndpointTest.Infrastructure;

/**
 * {@link WebEndpointInfrastructureProvider} for WebFlux.
 *
 * @author Stephane Nicoll
 */
class WebFluxWebEndpointInfrastructureProvider implements WebEndpointInfrastructureProvider {

	@Override
	public boolean supports(Infrastructure infrastructure) {
		return infrastructure == Infrastructure.WEBFLUX;
	}

	@Override
	public List<Class<?>> getInfrastructureConfiguration(Infrastructure infrastructure) {
		return List.of(WebFluxEndpointConfiguration.class);
	}

}
