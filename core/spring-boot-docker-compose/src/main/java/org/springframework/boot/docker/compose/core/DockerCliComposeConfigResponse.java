/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.core;

import java.util.Map;

/**
 * Response from {@link DockerCliCommand.ComposeConfig docker compose config}.
 *
 * @param name project name
 * @param services services
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
record DockerCliComposeConfigResponse(String name, Map<String, DockerCliComposeConfigResponse.Service> services) {

	/**
	 * Docker compose service.
	 *
	 * @param image the image
	 */
	record Service(String image) {

	}

}
