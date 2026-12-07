/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.grpc.testing.localserverport

import io.grpc.ManagedChannel

class HelloWorldGrpc {

	interface HelloWorldBlockingStub {

		fun sayHello(request: HelloRequest): HelloReply

	}

	companion object {
		fun newBlockingStub(channel: ManagedChannel): HelloWorldBlockingStub {
			throw IllegalStateException()
		}
	}

}
