/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.grpc.testing.localserverport;

import io.grpc.ManagedChannel;

interface HelloWorldGrpc {

	static HelloWorldBlockingStub newBlockingStub(ManagedChannel channel) {
		throw new IllegalStateException();
	}

	interface HelloWorldBlockingStub {

		HelloReply sayHello(HelloRequest request);

	}

}
