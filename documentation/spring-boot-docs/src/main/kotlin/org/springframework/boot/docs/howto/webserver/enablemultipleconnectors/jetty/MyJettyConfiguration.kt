/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.howto.webserver.enablemultipleconnectors.jetty

import org.eclipse.jetty.server.Server
import org.eclipse.jetty.server.ServerConnector
import org.springframework.boot.jetty.ConfigurableJettyWebServerFactory
import org.springframework.boot.jetty.JettyServerCustomizer
import org.springframework.boot.web.server.WebServerFactoryCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class MyJettyConfiguration {

	@Bean
	fun connectorCustomizer(): WebServerFactoryCustomizer<ConfigurableJettyWebServerFactory> {
		return WebServerFactoryCustomizer { jetty: ConfigurableJettyWebServerFactory ->
			jetty.addServerCustomizers(JettyServerCustomizer { server: Server ->
				val connector = ServerConnector(server)
				connector.setPort(8081)
				server.addConnector(connector)
			})
		}
	}

}
