/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.autoconfigure;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.Aware;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Filters configuration class candidates using {@link AutoConfigurationImportFilter}
 * implementations and {@link AutoConfigurationMetadata}.
 *
 * @author Phillip Webb
 * @author Stephane Nicoll
 * @author Manthan Sharma
 * @since 4.3.0
 */
public final class ConfigurationClassFilter {

	private static final Log logger = LogFactory.getLog(ConfigurationClassFilter.class);

	private final AutoConfigurationMetadata autoConfigurationMetadata;

	private final List<AutoConfigurationImportFilter> filters;

	public ConfigurationClassFilter(ClassLoader classLoader, @Nullable BeanFactory beanFactory,
			@Nullable Environment environment, @Nullable ResourceLoader resourceLoader) {
		this(classLoader, loadFilters(classLoader, beanFactory, environment, resourceLoader));
	}

	ConfigurationClassFilter(ClassLoader classLoader, List<AutoConfigurationImportFilter> filters) {
		Assert.notNull(classLoader, "'classLoader' must not be null");
		Assert.notNull(filters, "'filters' must not be null");
		this.autoConfigurationMetadata = AutoConfigurationMetadataLoader.loadMetadata(classLoader);
		this.filters = filters;
	}

	/**
	 * Filter the given candidate configuration class names.
	 * @param configurations the candidate configuration class names
	 * @return the filtered configuration class names
	 */
	public List<String> filter(List<String> configurations) {
		long startTime = System.nanoTime();
		@Nullable String[] candidates = StringUtils.toStringArray(configurations);
		boolean skipped = false;
		for (AutoConfigurationImportFilter filter : this.filters) {
			boolean[] match = filter.match(candidates, this.autoConfigurationMetadata);
			for (int i = 0; i < match.length; i++) {
				if (!match[i]) {
					candidates[i] = null;
					skipped = true;
				}
			}
		}
		if (!skipped) {
			return configurations;
		}
		List<String> result = new ArrayList<>(candidates.length);
		for (String candidate : candidates) {
			if (candidate != null) {
				result.add(candidate);
			}
		}
		if (logger.isTraceEnabled()) {
			int numberFiltered = configurations.size() - result.size();
			logger.trace("Filtered " + numberFiltered + " configuration class in "
					+ TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime) + " ms");
		}
		return result;
	}

	private static List<AutoConfigurationImportFilter> loadFilters(ClassLoader classLoader,
			@Nullable BeanFactory beanFactory, @Nullable Environment environment,
			@Nullable ResourceLoader resourceLoader) {
		Assert.notNull(classLoader, "'classLoader' must not be null");
		List<AutoConfigurationImportFilter> filters = SpringFactoriesLoader
			.loadFactories(AutoConfigurationImportFilter.class, classLoader);
		for (AutoConfigurationImportFilter filter : filters) {
			invokeAwareMethods(filter, classLoader, beanFactory, environment, resourceLoader);
		}
		return filters;
	}

	static void invokeAwareMethods(Object instance, @Nullable ClassLoader beanClassLoader,
			@Nullable BeanFactory beanFactory, @Nullable Environment environment,
			@Nullable ResourceLoader resourceLoader) {
		if (instance instanceof Aware) {
			if (beanClassLoader != null && instance instanceof BeanClassLoaderAware beanClassLoaderAwareInstance) {
				beanClassLoaderAwareInstance.setBeanClassLoader(beanClassLoader);
			}
			if (beanFactory != null && instance instanceof BeanFactoryAware beanFactoryAwareInstance) {
				beanFactoryAwareInstance.setBeanFactory(beanFactory);
			}
			if (environment != null && instance instanceof EnvironmentAware environmentAwareInstance) {
				environmentAwareInstance.setEnvironment(environment);
			}
			if (resourceLoader != null && instance instanceof ResourceLoaderAware resourceLoaderAwareInstance) {
				resourceLoaderAwareInstance.setResourceLoader(resourceLoader);
			}
		}
	}

}
