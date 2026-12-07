/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.security.autoconfigure.actuate.web.servlet;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.jersey.autoconfigure.JerseyApplicationPath;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletPath;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.util.pattern.PathPatternParser;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SecurityRequestMatchersManagementContextConfiguration}.
 *
 * @author Madhura Bhave
 */
class SecurityRequestMatchersManagementContextConfigurationTests {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(SecurityRequestMatchersManagementContextConfiguration.class));

	@Test
	void configurationConditionalOnWebApplication() {
		new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(SecurityRequestMatchersManagementContextConfiguration.class))
			.withUserConfiguration(TestMvcConfiguration.class)
			.run((context) -> assertThat(context).doesNotHaveBean(RequestMatcherProvider.class));
	}

	@Test
	void configurationConditionalOnRequestMatcherClass() {
		this.contextRunner
			.withClassLoader(new FilteredClassLoader("org.springframework.security.web.util.matcher.RequestMatcher"))
			.run((context) -> assertThat(context).doesNotHaveBean(RequestMatcherProvider.class));
	}

	@Test
	void registersRequestMatcherProviderIfMvcPresent() {
		this.contextRunner.withUserConfiguration(TestMvcConfiguration.class).run((context) -> {
			PathPatternRequestMatcherProvider matcherProvider = context
				.getBean(PathPatternRequestMatcherProvider.class);
			RequestMatcher requestMatcher = matcherProvider.getRequestMatcher("/example", null);
			assertThat(requestMatcher).extracting("pattern")
				.isEqualTo(PathPatternParser.defaultInstance.parse("/custom/example"));
		});
	}

	@Test
	void registersRequestMatcherForJerseyProviderIfJerseyPresentAndMvcAbsent() {
		this.contextRunner.withClassLoader(new FilteredClassLoader("org.springframework.web.servlet.DispatcherServlet"))
			.withUserConfiguration(TestJerseyConfiguration.class)
			.run((context) -> {
				PathPatternRequestMatcherProvider matcherProvider = context
					.getBean(PathPatternRequestMatcherProvider.class);
				RequestMatcher requestMatcher = matcherProvider.getRequestMatcher("/example", null);
				assertThat(requestMatcher).extracting("pattern")
					.isEqualTo(PathPatternParser.defaultInstance.parse("/admin/example"));
			});
	}

	@Test
	void mvcRequestMatcherProviderConditionalOnDispatcherServletClass() {
		this.contextRunner.withClassLoader(new FilteredClassLoader("org.springframework.web.servlet.DispatcherServlet"))
			.run((context) -> assertThat(context).doesNotHaveBean(PathPatternRequestMatcherProvider.class));
	}

	@Test
	void mvcRequestMatcherProviderConditionalOnDispatcherServletPathBean() {
		new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(SecurityRequestMatchersManagementContextConfiguration.class))
			.run((context) -> assertThat(context).doesNotHaveBean(PathPatternRequestMatcherProvider.class));
	}

	@Test
	void jerseyRequestMatcherProviderConditionalOnResourceConfigClass() {
		this.contextRunner.withClassLoader(new FilteredClassLoader("org.glassfish.jersey.server.ResourceConfig"))
			.run((context) -> assertThat(context).doesNotHaveBean(PathPatternRequestMatcherProvider.class));
	}

	@Test
	void jerseyRequestMatcherProviderConditionalOnJerseyApplicationPathBean() {
		new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(SecurityRequestMatchersManagementContextConfiguration.class))
			.withClassLoader(new FilteredClassLoader("org.springframework.web.servlet.DispatcherServlet"))
			.run((context) -> assertThat(context).doesNotHaveBean(PathPatternRequestMatcherProvider.class));
	}

	@Configuration(proxyBeanMethods = false)
	static class TestMvcConfiguration {

		@Bean
		DispatcherServletPath dispatcherServletPath() {
			return () -> "/custom";
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class TestJerseyConfiguration {

		@Bean
		JerseyApplicationPath jerseyApplicationPath() {
			return () -> "/admin";
		}

	}

}
