/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.grpc.testing.localserverport;

interface HelloReply {

	String getMessage();

	static Builder newBuilder() {
		throw new IllegalStateException();
	}

	interface Builder {

		Builder setMessage(String message);

		HelloReply build();

	}

}
