/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webflux.autoconfigure;

import org.springframework.web.server.adapter.WebHttpHandlerBuilder;

/**
 * Callback interface used to customize a {@link WebHttpHandlerBuilder}.
 *
 * @author Lasse Wulff
 * @since 4.0.0
 */
@FunctionalInterface
public interface WebHttpHandlerBuilderCustomizer {

	/**
	 * Callback to customize a {@link WebHttpHandlerBuilder} instance.
	 * @param webHttpHandlerBuilder the {@link WebHttpHandlerBuilder} to customize
	 */
	void customize(WebHttpHandlerBuilder webHttpHandlerBuilder);

}
