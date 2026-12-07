/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.grpc.client.stubbeans

class HelloWorldGrpc {

	interface HelloWorldBlockingStub {

		fun sayHello(request: HelloRequest): HelloReply

	}

}
