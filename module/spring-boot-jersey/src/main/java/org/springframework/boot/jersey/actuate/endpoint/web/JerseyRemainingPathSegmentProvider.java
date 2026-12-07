/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jersey.actuate.endpoint.web;

import jakarta.ws.rs.container.ContainerRequestContext;

/**
 * Strategy interface used to provide the remaining path segments for a Jersey actuator
 * endpoint.
 *
 * @author Madhura Bhave
 */
interface JerseyRemainingPathSegmentProvider {

	String get(ContainerRequestContext requestContext, String matchAllRemainingPathSegmentsVariable);

}
