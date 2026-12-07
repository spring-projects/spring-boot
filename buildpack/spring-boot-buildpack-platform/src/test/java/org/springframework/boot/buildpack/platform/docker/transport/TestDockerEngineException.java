/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker.transport;

import java.net.URI;

import org.jspecify.annotations.Nullable;

/**
 * Subclass of {@link DockerEngineException} for testing.
 *
 * @author Phillip Webb
 */
public class TestDockerEngineException extends DockerEngineException {

	public TestDockerEngineException(String host, URI uri, int statusCode, @Nullable String reasonPhrase,
			@Nullable Errors errors, @Nullable Message responseMessage, byte @Nullable [] content) {
		super(host, uri, statusCode, reasonPhrase, errors, responseMessage, content);
	}

}
