/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.autoconfigure;

import java.net.URI;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.boot.tomcat.autoconfigure.servlet.TomcatServletWebServerAutoConfiguration;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.boot.web.server.servlet.context.AnnotationConfigServletWebServerApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the welcome page.
 *
 * @author Madhura Bhave
 * @author Andy Wilkinson
 */
@WithResource(name = "static/index.html", content = "custom welcome page")
class WelcomePageIntegrationTests {

	private WebApplicationContextRunner contextRunner = new WebApplicationContextRunner(
			AnnotationConfigServletWebServerApplicationContext::new)
		.withPropertyValues("spring.web.resources.chain.strategy.content.enabled=true", "server.port=0")
		.withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class,
				WebMvcAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
				TomcatServletWebServerAutoConfiguration.class, DispatcherServletAutoConfiguration.class));

	private final TestRestTemplate template = new TestRestTemplate();

	@Test
	void contentStrategyWithWelcomePage() {
		this.contextRunner.run((context) -> {
			WebServer webServer = ((WebServerApplicationContext) context.getSourceApplicationContext()).getWebServer();
			assertThat(webServer).isNotNull();
			int port = webServer.getPort();
			RequestEntity<?> entity = RequestEntity.get(new URI("http://localhost:" + port + "/"))
				.header("Accept", MediaType.ALL.toString())
				.build();
			ResponseEntity<String> content = this.template.exchange(entity, String.class);
			assertThat(content.getBody()).contains("custom welcome page");
			assertThat(content.getStatusCode()).isEqualTo(HttpStatus.OK);
		});
	}

	@Test
	void notAcceptableWelcomePage() {
		this.contextRunner.run((context) -> {
			WebServer webServer = ((WebServerApplicationContext) context.getSourceApplicationContext()).getWebServer();
			assertThat(webServer).isNotNull();
			int port = webServer.getPort();
			RequestEntity<?> entity = RequestEntity.get(new URI("http://localhost:" + port + "/"))
				.header("Accept", "spring/boot")
				.build();
			ResponseEntity<String> content = this.template.exchange(entity, String.class);
			assertThat(content.getStatusCode()).isEqualTo(HttpStatus.NOT_ACCEPTABLE);
		});
	}

}
