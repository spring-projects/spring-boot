/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.core;

/**
 * {@link DockerException} thrown if the docker JSON cannot be parsed.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @since 3.1.0
 */
public class DockerOutputParseException extends DockerException {

	DockerOutputParseException(String json, Throwable cause) {
		super("Failed to parse docker JSON:\n\n" + json, cause);
	}

}
