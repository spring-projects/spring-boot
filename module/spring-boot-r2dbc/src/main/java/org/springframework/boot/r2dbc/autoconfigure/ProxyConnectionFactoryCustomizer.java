/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc.autoconfigure;

import io.r2dbc.proxy.ProxyConnectionFactory.Builder;

/**
 * Callback interface that can be used to customize a {@link Builder}.
 *
 * @author Tadaya Tsuyukubo
 * @since 4.0.0
 */
@FunctionalInterface
public interface ProxyConnectionFactoryCustomizer {

	/**
	 * Callback to customize a {@link Builder} instance.
	 * @param builder the builder to customize
	 */
	void customize(Builder builder);

}
