/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure.logging;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.context.annotation.Conditional;

/**
 * {@link Conditional @Conditional} that checks whether logging export is enabled. It
 * matches if the value of the {@code management.logging.export.enabled} property is
 * {@code true} or if it is not configured. If the {@link #value() logging exporter name}
 * is set, the {@code management.logging.export.<name>.enabled} property can be used to
 * control the behavior for the specific logging exporter. In that case, the
 * exporter-specific property takes precedence over the global property.
 *
 * @author Moritz Halbritter
 * @author Dmytro Nosan
 * @since 3.4.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
@Documented
@Conditional(OnEnabledLoggingExportCondition.class)
public @interface ConditionalOnEnabledLoggingExport {

	/**
	 * Name of the logging exporter.
	 * @return the name of the logging exporter
	 */
	String value() default "";

}
