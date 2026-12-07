/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.grpc.server;

import io.grpc.stub.StreamObserver;

class HelloWorldGrpc {

	abstract static class HelloWorldImplBase {

		abstract void sayHello(HelloRequest request, StreamObserver<HelloReply> responseObserver);

	}

}
