/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.test.autoconfigure;

import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ContextConfigurationAttributes;
import org.springframework.test.context.ContextCustomizer;
import org.springframework.test.context.ContextCustomizerFactory;
import org.springframework.test.context.MergedContextConfiguration;
import org.springframework.test.context.TestContextAnnotationUtils;

/**
 * {@link ContextCustomizerFactory} that globally disables metrics export in tests. The
 * behaviour can be controlled with {@link AutoConfigureTracing} on the test class or via
 * the {@value #AUTO_CONFIGURE_PROPERTY} property.
 *
 * @author Chris Bono
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 */
class TracingContextCustomizerFactory implements ContextCustomizerFactory {

	static final String AUTO_CONFIGURE_PROPERTY = "spring.test.tracing.export";

	@Override
	public ContextCustomizer createContextCustomizer(Class<?> testClass,
			List<ContextConfigurationAttributes> configAttributes) {
		AutoConfigureTracing annotation = TestContextAnnotationUtils.findMergedAnnotation(testClass,
				AutoConfigureTracing.class);
		return new DisableTracingExportContextCustomizer(annotation);
	}

	private static class DisableTracingExportContextCustomizer implements ContextCustomizer {

		private final @Nullable AutoConfigureTracing annotation;

		DisableTracingExportContextCustomizer(@Nullable AutoConfigureTracing annotation) {
			this.annotation = annotation;
		}

		@Override
		public void customizeContext(ConfigurableApplicationContext context,
				MergedContextConfiguration mergedContextConfiguration) {
			if (isTracingDisabled(context.getEnvironment())) {
				TestPropertyValues.of("management.tracing.export.enabled=false").applyTo(context);
			}
		}

		private boolean isTracingDisabled(Environment environment) {
			if (this.annotation != null) {
				return !this.annotation.export();
			}
			return !environment.getProperty(AUTO_CONFIGURE_PROPERTY, Boolean.class, false);
		}

		@Override
		public boolean equals(@Nullable Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()) {
				return false;
			}
			DisableTracingExportContextCustomizer that = (DisableTracingExportContextCustomizer) o;
			return Objects.equals(this.annotation, that.annotation);
		}

		@Override
		public int hashCode() {
			return Objects.hash(this.annotation);
		}

	}

}
