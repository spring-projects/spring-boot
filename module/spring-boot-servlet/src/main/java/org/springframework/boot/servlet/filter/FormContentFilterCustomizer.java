/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.servlet.filter;

/**
 * Customizer for the auto-configured {@link OrderedFormContentFilter}. Beans of
 * this type are applied to the filter by the auto-configuration that creates
 * it, in order, allowing other auto-configurations (for example, a web
 * server's) to configure the filter from their own properties.
 *
 * @see OrderedFormContentFilter
 */
@FunctionalInterface
public interface FormContentFilterCustomizer {

	/**
	 * Customizes the given {@code filter}.
	 * @param filter the filter to customize
	 */
	void customize(OrderedFormContentFilter filter);

}
