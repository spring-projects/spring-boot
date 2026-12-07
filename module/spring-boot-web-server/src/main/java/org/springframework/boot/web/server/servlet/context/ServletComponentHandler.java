/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server.servlet.context;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.core.type.filter.TypeFilter;
import org.springframework.util.Assert;

/**
 * Abstract base class for handlers of Servlet components discovered through classpath
 * scanning.
 *
 * @author Andy Wilkinson
 */
abstract class ServletComponentHandler {

	private final Class<? extends Annotation> annotationType;

	private final TypeFilter typeFilter;

	protected ServletComponentHandler(Class<? extends Annotation> annotationType) {
		this.typeFilter = new AnnotationTypeFilter(annotationType);
		this.annotationType = annotationType;
	}

	TypeFilter getTypeFilter() {
		return this.typeFilter;
	}

	protected String[] extractUrlPatterns(Map<String, @Nullable Object> attributes) {
		String[] value = (String[]) attributes.get("value");
		String[] urlPatterns = (String[]) attributes.get("urlPatterns");
		Assert.state(urlPatterns != null, "'urlPatterns' must not be null");
		Assert.state(value != null, "'value' must not be null");
		if (urlPatterns.length > 0) {
			Assert.state(value.length == 0, "The urlPatterns and value attributes are mutually exclusive");
			return urlPatterns;
		}
		return value;
	}

	protected final Map<String, String> extractInitParameters(Map<String, @Nullable Object> attributes) {
		Map<String, String> initParameters = new HashMap<>();
		AnnotationAttributes[] initParams = (AnnotationAttributes[]) attributes.get("initParams");
		Assert.state(initParams != null, "'initParams' must not be null");
		for (AnnotationAttributes initParam : initParams) {
			String name = (String) initParam.get("name");
			String value = (String) initParam.get("value");
			Assert.state(name != null, "'name' must not be null");
			Assert.state(value != null, "'value' must not be null");
			initParameters.put(name, value);
		}
		return initParameters;
	}

	void handle(AnnotatedBeanDefinition beanDefinition, BeanDefinitionRegistry registry) {
		Map<String, @Nullable Object> attributes = beanDefinition.getMetadata()
			.getAnnotationAttributes(this.annotationType.getName());
		if (attributes != null) {
			doHandle(attributes, beanDefinition, registry);
		}
	}

	protected abstract void doHandle(Map<String, @Nullable Object> attributes, AnnotatedBeanDefinition beanDefinition,
			BeanDefinitionRegistry registry);

}
