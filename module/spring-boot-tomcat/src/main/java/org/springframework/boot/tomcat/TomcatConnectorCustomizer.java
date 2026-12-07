/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat;

import org.apache.catalina.connector.Connector;

/**
 * Callback interface that can be used to customize a Tomcat {@link Connector}.
 *
 * @author Dave Syer
 * @since 4.0.0
 * @see ConfigurableTomcatWebServerFactory
 */
@FunctionalInterface
public interface TomcatConnectorCustomizer {

	/**
	 * Customize the connector.
	 * @param connector the connector to customize
	 */
	void customize(Connector connector);

}
