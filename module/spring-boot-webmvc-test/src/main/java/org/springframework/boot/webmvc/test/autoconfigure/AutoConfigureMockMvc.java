/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.htmlunit.WebClient;
import org.openqa.selenium.WebDriver;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.PropertyMapping;
import org.springframework.boot.test.context.PropertyMapping.Skip;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Annotation that can be applied to a test class to enable and configure
 * auto-configuration of {@link MockMvc}. If AssertJ is available a {@link MockMvcTester}
 * is auto-configured as well.
 *
 * @author Phillip Webb
 * @since 4.0.0
 * @see MockMvcAutoConfiguration
 * @see SpringBootMockMvcBuilderCustomizer
 */
@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@ImportAutoConfiguration
@PropertyMapping("spring.test.mockmvc")
public @interface AutoConfigureMockMvc {

	/**
	 * If filters from the application context should be registered with MockMVC. Defaults
	 * to {@code true}.
	 * @return if filters should be added
	 */
	boolean addFilters() default true;

	/**
	 * How {@link MvcResult} information should be printed after each MockMVC invocation.
	 * @return how information is printed
	 */
	@PropertyMapping(skip = Skip.ON_DEFAULT_VALUE)
	MockMvcPrint print() default MockMvcPrint.DEFAULT;

	/**
	 * If {@link MvcResult} information should be printed only if the test fails.
	 * @return {@code true} if printing only occurs on failure
	 */
	boolean printOnlyOnFailure() default true;

	/**
	 * Settings for the integration between MockMVC and HtmlUnit.
	 * @return the HtmlUnit settings
	 */
	@PropertyMapping("htmlunit")
	HtmlUnit htmlUnit() default @HtmlUnit;

	/**
	 * HtmlUnit settings.
	 */
	@Target({ ElementType.TYPE, ElementType.METHOD })
	@Retention(RetentionPolicy.RUNTIME)
	@Documented
	@Inherited
	@interface HtmlUnit {

		/**
		 * The URL that should be used when expanding relative paths.
		 * @return the URL used to expand relative paths
		 */
		String url() default "http://localhost";

		/**
		 * If a {@link WebClient} should be auto-configured when HtmlUnit is on the
		 * classpath. Defaults to {@code true}.
		 * @return if a {@link WebClient} is auto-configured
		 */
		@PropertyMapping("webclient.enabled")
		boolean webClient() default true;

		/**
		 * If a {@link WebDriver} should be auto-configured when Selenium is on the
		 * classpath. Defaults to {@code true}.
		 * @return if a {@link WebDriver} is auto-configured
		 */
		@PropertyMapping("webdriver.enabled")
		boolean webDriver() default true;

	}

}
