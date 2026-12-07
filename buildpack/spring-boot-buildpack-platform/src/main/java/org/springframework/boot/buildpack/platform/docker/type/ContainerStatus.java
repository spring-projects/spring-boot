/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker.type;

import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandles;

import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.NullNode;

import org.springframework.boot.buildpack.platform.json.MappedObject;
import org.springframework.util.Assert;

/**
 * Status details returned from {@code Docker container wait}.
 *
 * @author Scott Frederick
 * @since 2.3.0
 */
public class ContainerStatus extends MappedObject {

	private final int statusCode;

	private final @Nullable String waitingErrorMessage;

	ContainerStatus(int statusCode, @Nullable String waitingErrorMessage) {
		super(NullNode.getInstance(), MethodHandles.lookup());
		this.statusCode = statusCode;
		this.waitingErrorMessage = waitingErrorMessage;
	}

	ContainerStatus(JsonNode node) {
		super(node, MethodHandles.lookup());
		this.statusCode = extractStatusCode();
		this.waitingErrorMessage = valueAt("/Error/Message", String.class);
	}

	private Integer extractStatusCode() {
		Integer result = valueAt("/StatusCode", Integer.class);
		Assert.state(result != null, "'result' must not be null");
		return result;
	}

	/**
	 * Return the container exit status code.
	 * @return the exit status code
	 */
	public int getStatusCode() {
		return this.statusCode;
	}

	/**
	 * Return a message indicating an error waiting for a container to stop.
	 * @return the waiting error message
	 */
	public @Nullable String getWaitingErrorMessage() {
		return this.waitingErrorMessage;
	}

	/**
	 * Create a new {@link ContainerStatus} instance from the specified JSON content
	 * stream.
	 * @param content the JSON content stream
	 * @return a new {@link ContainerStatus} instance
	 * @throws IOException on IO error
	 */
	public static ContainerStatus of(InputStream content) throws IOException {
		return of(content, ContainerStatus::new);
	}

	/**
	 * Create a new {@link ContainerStatus} instance with the specified values.
	 * @param statusCode the status code
	 * @param errorMessage the error message
	 * @return a new {@link ContainerStatus} instance
	 */
	public static ContainerStatus of(int statusCode, @Nullable String errorMessage) {
		return new ContainerStatus(statusCode, errorMessage);
	}

}
