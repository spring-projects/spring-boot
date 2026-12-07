/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure.logging;

import io.opentelemetry.sdk.logs.SdkLoggerProvider;
import io.opentelemetry.sdk.logs.SdkLoggerProviderBuilder;

/**
 * Callback interface that can be used to customize the {@link SdkLoggerProviderBuilder}
 * that is used to create the auto-configured {@link SdkLoggerProvider}.
 *
 * @author Toshiaki Maki
 * @since 4.0.0
 */
@FunctionalInterface
public interface SdkLoggerProviderBuilderCustomizer {

	/**
	 * Customize the given {@code builder}.
	 * @param builder the builder to customize
	 */
	void customize(SdkLoggerProviderBuilder builder);

}
