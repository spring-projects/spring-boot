/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.web.reactive.webflux;

import reactor.core.publisher.Mono;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

@Component
public class MyUserHandler {

	public Mono<ServerResponse> getUser(ServerRequest request) {
		/**/ return ServerResponse.ok().build();
	}

	public Mono<ServerResponse> getUserCustomers(ServerRequest request) {
		/**/ return ServerResponse.ok().build();
	}

	public Mono<ServerResponse> deleteUser(ServerRequest request) {
		/**/ return ServerResponse.ok().build();
	}

}
