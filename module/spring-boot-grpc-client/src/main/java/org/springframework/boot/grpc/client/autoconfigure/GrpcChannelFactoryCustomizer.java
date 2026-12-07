/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.client.autoconfigure;

import org.springframework.grpc.client.GrpcChannelFactory;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link GrpcChannelFactory} before it is fully initialized, in particular to tune its
 * configuration.
 *
 * @author Chris Bono
 * @since 4.1.0
 */
@FunctionalInterface
public interface GrpcChannelFactoryCustomizer {

	/**
	 * Customize the given {@link GrpcChannelFactory}.
	 * @param factory the factory to customize
	 */
	void customize(GrpcChannelFactory factory);

}
