/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.autoconfigure;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.env.Environment;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ConfigurationClassFilter}.
 *
 * @author Manthan Sharma
 */
class ConfigurationClassFilterTests {

	@Test
	@WithResource(name = "META-INF/spring-autoconfigure-metadata.properties", content = """
			com.example.MatchingConfig=
			com.example.MatchingConfig.ConditionalOnClass=java.lang.String
			com.example.NonMatchingConfig=
			com.example.NonMatchingConfig.ConditionalOnClass=com.example.MissingType
			""")
	void filterUsesLoadedFiltersAndMetadata() {
		ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		ConfigurationClassFilter filter = new ConfigurationClassFilter(classLoader, new DefaultListableBeanFactory(),
				new MockEnvironment(), new DefaultResourceLoader());
		List<String> filtered = filter.filter(List.of("com.example.MatchingConfig", "com.example.NonMatchingConfig"));
		assertThat(filtered).containsExactly("com.example.MatchingConfig");
	}

	@Test
	void filterAppliesCustomFiltersAndInvokesAwareCallbacks() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		MockEnvironment environment = new MockEnvironment();
		DefaultResourceLoader resourceLoader = new DefaultResourceLoader();
		RecordingImportFilter importFilter = new RecordingImportFilter();
		ConfigurationClassFilter.invokeAwareMethods(importFilter, getClass().getClassLoader(), beanFactory, environment,
				resourceLoader);
		ConfigurationClassFilter filter = new ConfigurationClassFilter(getClass().getClassLoader(),
				List.of(importFilter));
		List<String> filtered = filter.filter(List.of("com.example.Keep", "com.example.Skip"));
		assertThat(filtered).containsExactly("com.example.Keep");
		assertThat(importFilter.beanClassLoader).isSameAs(getClass().getClassLoader());
		assertThat(importFilter.beanFactory).isSameAs(beanFactory);
		assertThat(importFilter.environment).isSameAs(environment);
		assertThat(importFilter.resourceLoader).isSameAs(resourceLoader);
	}

	private static final class RecordingImportFilter implements AutoConfigurationImportFilter, BeanClassLoaderAware,
			BeanFactoryAware, EnvironmentAware, ResourceLoaderAware {

		private @Nullable ClassLoader beanClassLoader;

		private @Nullable BeanFactory beanFactory;

		private @Nullable Environment environment;

		private @Nullable ResourceLoader resourceLoader;

		@Override
		public boolean[] match(@Nullable String[] autoConfigurationClasses,
				AutoConfigurationMetadata autoConfigurationMetadata) {
			boolean[] matches = new boolean[autoConfigurationClasses.length];
			for (int i = 0; i < autoConfigurationClasses.length; i++) {
				matches[i] = !"com.example.Skip".equals(autoConfigurationClasses[i]);
			}
			return matches;
		}

		@Override
		public void setBeanClassLoader(ClassLoader classLoader) {
			this.beanClassLoader = classLoader;
		}

		@Override
		public void setBeanFactory(BeanFactory beanFactory) {
			this.beanFactory = beanFactory;
		}

		@Override
		public void setEnvironment(Environment environment) {
			this.environment = environment;
		}

		@Override
		public void setResourceLoader(ResourceLoader resourceLoader) {
			this.resourceLoader = resourceLoader;
		}

	}

}
