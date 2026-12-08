/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import java.io.IOException;
import java.util.function.Consumer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.aot.AotDetector;
import org.springframework.aot.generate.GeneratedFiles.Kind;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.beans.factory.aot.BeanRegistrationAotProcessor;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.actuate.autoconfigure.endpoint.EndpointAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.endpoint.web.WebEndpointAutoConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.server.servlet.MockServletWebServer;
import org.springframework.boot.web.server.servlet.MockServletWebServerFactory;
import org.springframework.boot.web.server.servlet.context.AnnotationConfigServletWebServerApplicationContext;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.test.tools.CompileWithForkedClassLoader;
import org.springframework.core.test.tools.TestCompiler;
import org.springframework.javapoet.ClassName;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.util.StringUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.willAnswer;

/**
 * AOT tests for {@link ChildManagementContextInitializer}.
 *
 * @author Phillip Webb
 */
@ExtendWith(OutputCaptureExtension.class)
class ChildManagementContextInitializerAotTests {

	@Test
	@CompileWithForkedClassLoader
	@SuppressWarnings("unchecked")
	void aotContributedInitializerStartsManagementContext(CapturedOutput output) throws IOException {
		AnnotationConfigServletWebServerApplicationContext context = new AnnotationConfigServletWebServerApplicationContext();
		context.register(ManagementContextAutoConfiguration.class, WebEndpointAutoConfiguration.class,
				EndpointAutoConfiguration.class);
		context.register(WebServerConfiguration.class, TestServletManagementContextConfiguration.class);
		context.setEnvironment(
				new MockEnvironment().withProperty("server.port", "0").withProperty("management.server.port", "0"));
		TestGenerationContext generationContext = new TestGenerationContext(TestTarget.class);
		ClassName className = new ApplicationContextAotGenerator().processAheadOfTime(context, generationContext);
		generationContext.writeGeneratedContent();
		TestCompiler compiler = TestCompiler.forSystem();
		compiler.with(generationContext).compile((compiled) -> {
			ServletWebServerApplicationContext freshApplicationContext = new ServletWebServerApplicationContext();
			TestPropertyValues.of("server.port=0", "management.server.port=0").applyTo(freshApplicationContext);
			ApplicationContextInitializer<GenericApplicationContext> initializer = compiled
				.getInstance(ApplicationContextInitializer.class, className.toString());
			initializer.initialize(freshApplicationContext);
			assertThat(output).satisfies(numberOfOccurrences("WebServer started", 0));
			TestPropertyValues.of(AotDetector.AOT_ENABLED + "=true")
				.applyToSystemProperties(freshApplicationContext::refresh);
			assertThat(output).satisfies(numberOfOccurrences("WebServer started", 2));
			assertThat(freshApplicationContext
				.getBean(TestServletManagementContextConfiguration.class).factoryMethodInvoked).isFalse();
		});
		assertThat(generationContext.getGeneratedFiles()
			.getGeneratedFileContent(Kind.SOURCE,
					"org/springframework/boot/actuate/autoconfigure/web/server/ManagementContextFactory__BeanDefinitions.java"))
			.contains("ManagementContextFactory.forAot(WebApplicationType.SERVLET,");
		assertThat(BeanRegistrationAotProcessor.class.isAssignableFrom(ChildManagementContextInitializer.class))
			.isFalse();
	}

	private <T extends CharSequence> Consumer<T> numberOfOccurrences(String substring, int expectedCount) {
		return (charSequence) -> {
			int count = StringUtils.countOccurrencesOf(charSequence.toString(), substring);
			assertThat(count).isEqualTo(expectedCount);
		};
	}

	static class TestTarget {

	}

	@Configuration(proxyBeanMethods = false)
	static class TestServletManagementContextConfiguration {

		boolean factoryMethodInvoked;

		@Bean
		ManagementContextFactory managementContextFactory() {
			this.factoryMethodInvoked = true;
			return new ManagementContextFactory(WebApplicationType.SERVLET, LogOnStartServletWebServerFactory.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class WebServerConfiguration {

		@Bean
		LogOnStartServletWebServerFactory servletWebServerFactory() {
			return new LogOnStartServletWebServerFactory();
		}

	}

	static class LogOnStartServletWebServerFactory extends MockServletWebServerFactory {

		private static final Log log = LogFactory.getLog(LogOnStartServletWebServerFactory.class);

		@Override
		public MockServletWebServer getWebServer(ServletContextInitializer... initializers) {
			WebServer webServer = super.getWebServer(initializers);
			willAnswer((invocation) -> {
				log.info("WebServer started");
				return null;
			}).given(webServer).start();
			return (MockServletWebServer) webServer;
		}

	}

}
