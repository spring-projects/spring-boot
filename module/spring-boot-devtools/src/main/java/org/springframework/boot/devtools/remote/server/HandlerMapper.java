/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.remote.server;

import org.jspecify.annotations.Nullable;

import org.springframework.http.server.ServerHttpRequest;

/**
 * Interface to provide a mapping between a {@link ServerHttpRequest} and a
 * {@link Handler}.
 *
 * @author Phillip Webb
 * @since 1.3.0
 */
@FunctionalInterface
public interface HandlerMapper {

	/**
	 * Return the handler for the given request or {@code null}.
	 * @param request the request
	 * @return a {@link Handler} or {@code null}
	 */
	@Nullable Handler getHandler(ServerHttpRequest request);

}
