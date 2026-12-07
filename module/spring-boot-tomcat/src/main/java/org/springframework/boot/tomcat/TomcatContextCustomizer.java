/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat;

import org.apache.catalina.Context;

import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;

/**
 * Callback interface that can be used to customize a Tomcat {@link Context}.
 *
 * @author Dave Syer
 * @since 4.0.0
 * @see TomcatServletWebServerFactory
 */
@FunctionalInterface
public interface TomcatContextCustomizer {

	/**
	 * Customize the context.
	 * @param context the context to customize
	 */
	void customize(Context context);

}
