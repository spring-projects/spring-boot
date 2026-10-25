/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mustache.autoconfigure;

import java.io.Reader;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.samskivert.mustache.Mustache;
import com.samskivert.mustache.Template;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.mustache.servlet.view.MustacheView;
import org.springframework.boot.mustache.servlet.view.MustacheViewResolver;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.tomcat.autoconfigure.servlet.TomcatServletWebServerAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Controller;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.DispatcherServlet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.spy;

/**
 * Integration Tests for {@link MustacheAutoConfiguration}, {@link MustacheViewResolver}
 * and {@link MustacheView}.
 *
 * @author Dave Syer
 * @author Moritz Halbritter
 * @author Van Vo
 */
@DirtiesContext
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class MustacheAutoConfigurationServletIntegrationTests {

	@Autowired
	private RestTestClient restTestClient;

	@Autowired
	private Mustache.Compiler compiler;

	@Autowired
	private MustacheViewResolver viewResolver;

	@Test
	void shouldRenderTemplate() {
		String source = "Hello {{arg}}!";
		Template tmpl = Mustache.compiler().compile(source);
		Map<String, String> context = new HashMap<>();
		context.put("arg", "world");
		assertThat(tmpl.execute(context)).isEqualTo("Hello world!");
	}

	@Test
	void testHomePage() {
		this.restTestClient.get()
			.uri("/")
			.exchangeSuccessfully()
			.expectBody(String.class)
			.value((body) -> assertThat(body).contains("Hello World"));
	}

	@Test
	void testPartialPage() {
		this.restTestClient.get()
			.uri("/partial")
			.exchangeSuccessfully()
			.expectBody(String.class)
			.value((body) -> assertThat(body).contains("Hello World"));
	}

	@Test
	void cachedTemplateIsCompiledOnceForSeparateRequests() {
		this.viewResolver.clearCache();
		clearInvocations(this.compiler);
		for (String message : new String[] { "First request", "Second request" }) {
			this.restTestClient.get()
				.uri((uri) -> uri.path("/").queryParam("message", message).build())
				.exchangeSuccessfully()
				.expectBody(String.class)
				.value((body) -> assertThat(body).contains(message));
		}
		then(this.compiler).should().compile(any(Reader.class));
	}

	@Configuration(proxyBeanMethods = false)
	@Import(MinimalWebConfiguration.class)
	@Controller
	static class Application {

		@RequestMapping("/")
		String home(@RequestParam(defaultValue = "Hello World") String message, Map<String, Object> model) {
			model.put("time", new Date());
			model.put("message", message);
			model.put("title", "Hello App");
			return "home";
		}

		@RequestMapping("/partial")
		String layout(Map<String, Object> model) {
			model.put("time", new Date());
			model.put("message", "Hello World");
			model.put("title", "Hello App");
			return "partial";
		}

		@Bean
		Mustache.Compiler compiler() {
			return spy(Mustache.compiler()
				.withLoader(new MustacheResourceTemplateLoader(
						"classpath:/org/springframework/boot/mustache/autoconfigure/", ".html")));
		}

		@Bean
		MustacheViewResolver viewResolver(Mustache.Compiler compiler) {
			MustacheViewResolver resolver = new MustacheViewResolver(compiler);
			resolver.setPrefix("classpath:/org/springframework/boot/mustache/autoconfigure/");
			resolver.setSuffix(".html");
			return resolver;
		}

		static void main(String[] args) {
			SpringApplication.run(Application.class, args);
		}

	}

	@Configuration(proxyBeanMethods = false)
	@Import({ TomcatServletWebServerAutoConfiguration.class })
	static class MinimalWebConfiguration {

		@Bean
		DispatcherServlet dispatcherServlet() {
			return new DispatcherServlet();
		}

	}

}
