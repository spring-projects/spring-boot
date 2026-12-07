/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.autoconfigure;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@code ImportsContextCustomizerFactory} when used with
 * {@link ImportAutoConfiguration @ImportAutoConfiguration}.
 *
 * @author Phillip Webb
 * @author Andy Wilkinson
 */
class ImportsContextCustomizerFactoryWithAutoConfigurationTests {

	static @Nullable ApplicationContext contextFromTest;

	@Test
	void testClassesThatHaveSameAnnotationsShareAContext() {
		executeTests(ExampleTest1.class);
		ApplicationContext test1Context = contextFromTest;
		assertThat(test1Context).isNotNull();
		executeTests(ExampleTest3.class);
		ApplicationContext test2Context = contextFromTest;
		assertThat(test2Context).isNotNull();
		assertThat(test1Context).isSameAs(test2Context);
	}

	@Test
	void testClassesThatOnlyHaveDifferingUnrelatedAnnotationsShareAContext() {
		executeTests(ExampleTest1.class);
		ApplicationContext test1Context = contextFromTest;
		assertThat(test1Context).isNotNull();
		executeTests(ExampleTest2.class);
		ApplicationContext test2Context = contextFromTest;
		assertThat(test2Context).isNotNull();
		assertThat(test1Context).isSameAs(test2Context);
	}

	@Test
	void testClassesThatOnlyHaveDifferingPropertyMappedAnnotationAttributesDoNotShareAContext() {
		executeTests(ExampleTest1.class);
		ApplicationContext test1Context = contextFromTest;
		assertThat(test1Context).isNotNull();
		executeTests(ExampleTest4.class);
		ApplicationContext test2Context = contextFromTest;
		assertThat(test2Context).isNotNull();
		assertThat(test1Context).isNotSameAs(test2Context);
	}

	private void executeTests(Class<?> testClass) {
		LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
			.selectors(DiscoverySelectors.selectClass(testClass))
			.build();
		Launcher launcher = LauncherFactory.create();
		launcher.execute(request);
	}

	@ExampleTest
	@ContextConfiguration(classes = EmptyConfig.class)
	@Unrelated1
	static class ExampleTest1 {

		@Autowired
		private ApplicationContext context;

		@Test
		void test() {
			contextFromTest = this.context;
		}

	}

	@ExampleTest
	@ContextConfiguration(classes = EmptyConfig.class)
	@Unrelated2
	static class ExampleTest2 {

		@Autowired
		private ApplicationContext context;

		@Test
		void test() {
			contextFromTest = this.context;
		}

	}

	@ExampleTest
	@ContextConfiguration(classes = EmptyConfig.class)
	@Unrelated1
	static class ExampleTest3 {

		@Autowired
		private ApplicationContext context;

		@Test
		void test() {
			contextFromTest = this.context;
		}

	}

	@ExampleTest(attribute = false)
	@ContextConfiguration(classes = EmptyConfig.class)
	@Unrelated1
	static class ExampleTest4 {

		@Autowired
		private ApplicationContext context;

		@Test
		void test() {
			contextFromTest = this.context;
		}

	}

	@Retention(RetentionPolicy.RUNTIME)
	@interface Unrelated1 {

	}

	@Retention(RetentionPolicy.RUNTIME)
	@interface Unrelated2 {

	}

	@Configuration(proxyBeanMethods = false)
	@AutoConfigurationPackage
	static class EmptyConfig {

	}

}
