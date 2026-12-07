/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.autoconfigure.reactive;

import org.springframework.boot.http.client.reactive.ClientHttpConnectorBuilder;

/**
 * Customizer that can be used to modify the auto-configured
 * {@link ClientHttpConnectorBuilder} when its type matches.
 *
 * @param <B> the builder type
 * @author Phillip Webb
 * @since 3.5.0
 */
public interface ClientHttpConnectorBuilderCustomizer<B extends ClientHttpConnectorBuilder<?>> {

	/**
	 * Customize the given builder.
	 * @param builder the builder to customize
	 * @return the customized builder
	 */
	B customize(B builder);

}
