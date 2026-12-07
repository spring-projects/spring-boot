/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure;

import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.SdkTracerProviderBuilder;

/**
 * Callback interface that can be used to customize the {@link SdkTracerProviderBuilder}
 * that is used to create the auto-configured {@link SdkTracerProvider}.
 *
 * @author Yanming Zhou
 * @since 4.0.0
 */
@FunctionalInterface
public interface SdkTracerProviderBuilderCustomizer {

	/**
	 * Customize the given {@code builder}.
	 * @param builder the builder to customize
	 */
	void customize(SdkTracerProviderBuilder builder);

}
