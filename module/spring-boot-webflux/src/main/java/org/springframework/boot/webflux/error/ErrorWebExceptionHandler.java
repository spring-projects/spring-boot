/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webflux.error;

import org.springframework.web.server.WebExceptionHandler;

/**
 * Marker interface that indicates that a {@link WebExceptionHandler} is used to render
 * errors.
 *
 * @author Brian Clozel
 * @since 4.0.0
 */
@FunctionalInterface
public interface ErrorWebExceptionHandler extends WebExceptionHandler {

}
