/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server.servlet;

import jakarta.servlet.annotation.WebListener;

/**
 * Interface to be implemented by types that register {@link WebListener @WebListeners}.
 *
 * @author Andy Wilkinson
 * @since 4.0.0
 */
public interface WebListenerRegistrar {

	/**
	 * Register web listeners with the given registry.
	 * @param registry the web listener registry
	 */
	void register(WebListenerRegistry registry);

}
