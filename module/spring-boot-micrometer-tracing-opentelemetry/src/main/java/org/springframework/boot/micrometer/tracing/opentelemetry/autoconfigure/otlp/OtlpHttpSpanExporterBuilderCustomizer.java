/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure.otlp;

import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporterBuilder;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link OtlpHttpSpanExporterBuilder} to fine-tune its auto-configuration.
 *
 * @author Dmytro Nosan
 * @since 4.0.0
 */
@FunctionalInterface
public interface OtlpHttpSpanExporterBuilderCustomizer {

	/**
	 * Customize the {@link OtlpHttpSpanExporterBuilder}.
	 * @param builder the builder to customize
	 */
	void customize(OtlpHttpSpanExporterBuilder builder);

}
