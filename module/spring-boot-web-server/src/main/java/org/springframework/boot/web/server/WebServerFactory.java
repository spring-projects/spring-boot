/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server;

/**
 * Tagging interface for factories that create a {@link WebServer}.
 *
 * @author Phillip Webb
 * @since 2.0.0
 * @see WebServer
 * @see org.springframework.boot.web.server.servlet.ServletWebServerFactory
 * @see org.springframework.boot.web.server.reactive.ReactiveWebServerFactory
 */
public interface WebServerFactory {

}
