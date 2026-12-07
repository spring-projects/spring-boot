/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.grpc.test.autoconfigure;

import java.util.Collections;

import io.grpc.inprocess.InProcessServerBuilder;

import org.springframework.grpc.server.DefaultGrpcServerFactory;
import org.springframework.grpc.server.GrpcServerFactory;

/**
 * {@link GrpcServerFactory} for testing with in-process transport.
 *
 * @author Chris Bono
 * @author Phillip Webb
 */
class TestGrpcServerFactory extends DefaultGrpcServerFactory<InProcessServerBuilder> {

	TestGrpcServerFactory(String address) {
		super(address, Collections.emptyList(), null, null, null);
	}

	@Override
	protected InProcessServerBuilder newServerBuilder() {
		return InProcessServerBuilder.forName(address());
	}

}
