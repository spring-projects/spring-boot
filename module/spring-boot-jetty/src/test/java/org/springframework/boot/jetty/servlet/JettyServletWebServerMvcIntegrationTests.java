/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jetty.servlet;

import org.springframework.boot.jetty.JettyWebServer;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.boot.web.servlet.context.AbstractServletWebServerMvcIntegrationTests;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Integration tests for {@link ServletWebServerApplicationContext} and
 * {@link JettyWebServer} running Spring MVC.
 */
class JettyServletWebServerMvcIntegrationTests extends AbstractServletWebServerMvcIntegrationTests {

	protected JettyServletWebServerMvcIntegrationTests() {
		super(JettyConfig.class);
	}

	@Configuration(proxyBeanMethods = false)
	static class JettyConfig {

		@Bean
		JettyServletWebServerFactory webServerFactory() {
			return new JettyServletWebServerFactory(0);
		}

	}

}
