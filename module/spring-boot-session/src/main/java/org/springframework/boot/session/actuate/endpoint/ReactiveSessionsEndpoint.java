/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.session.actuate.endpoint;

import org.jspecify.annotations.Nullable;
import reactor.core.publisher.Mono;

import org.springframework.boot.actuate.endpoint.annotation.DeleteOperation;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.boot.session.actuate.endpoint.SessionsDescriptor.SessionDescriptor;
import org.springframework.session.ReactiveFindByIndexNameSessionRepository;
import org.springframework.session.ReactiveSessionRepository;
import org.springframework.session.Session;
import org.springframework.util.Assert;

/**
 * {@link Endpoint @Endpoint} to expose information about HTTP {@link Session}s on a
 * reactive stack.
 *
 * @author Vedran Pavic
 * @author Moritz Halbritter
 * @since 4.0.0
 */
@Endpoint(id = "sessions")
public class ReactiveSessionsEndpoint {

	private final ReactiveSessionRepository<? extends Session> sessionRepository;

	private final @Nullable ReactiveFindByIndexNameSessionRepository<? extends Session> indexedSessionRepository;

	/**
	 * Create a new {@link ReactiveSessionsEndpoint} instance.
	 * @param sessionRepository the session repository
	 * @param indexedSessionRepository the indexed session repository
	 */
	public ReactiveSessionsEndpoint(ReactiveSessionRepository<? extends Session> sessionRepository,
			@Nullable ReactiveFindByIndexNameSessionRepository<? extends Session> indexedSessionRepository) {
		Assert.notNull(sessionRepository, "'sessionRepository' must not be null");
		this.sessionRepository = sessionRepository;
		this.indexedSessionRepository = indexedSessionRepository;
	}

	@ReadOperation
	public Mono<SessionsDescriptor> sessionsForUsername(String username) {
		if (this.indexedSessionRepository == null) {
			return Mono.empty();
		}
		return this.indexedSessionRepository.findByPrincipalName(username).map(SessionsDescriptor::new);
	}

	@ReadOperation
	public Mono<SessionDescriptor> getSession(@Selector String sessionId) {
		return this.sessionRepository.findById(sessionId).map(SessionDescriptor::new);
	}

	@DeleteOperation
	public Mono<Void> deleteSession(@Selector String sessionId) {
		return this.sessionRepository.deleteById(sessionId);
	}

}
