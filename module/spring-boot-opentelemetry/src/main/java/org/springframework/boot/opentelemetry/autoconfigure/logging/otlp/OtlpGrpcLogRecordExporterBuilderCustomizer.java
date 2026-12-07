/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure.logging.otlp;

import io.opentelemetry.exporter.otlp.logs.OtlpGrpcLogRecordExporterBuilder;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link OtlpGrpcLogRecordExporterBuilder} whilst retaining default auto-configuration.
 *
 * @author Joaquin Santana
 * @since 4.1.0
 */
@FunctionalInterface
public interface OtlpGrpcLogRecordExporterBuilderCustomizer {

	/**
	 * Customize the {@link OtlpGrpcLogRecordExporterBuilder}.
	 * @param builder the builder to customize
	 */
	void customize(OtlpGrpcLogRecordExporterBuilder builder);

}
