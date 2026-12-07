/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.core;

import org.jspecify.annotations.Nullable;

/**
 * Response from {@link DockerCliCommand.ComposePs docker compose ps}.
 *
 * @param id the container ID
 * @param name the name of the service
 * @param image the image reference
 * @param state the state of the container
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
record DockerCliComposePsResponse(String id, String name, @Nullable String image, String state) {

}
