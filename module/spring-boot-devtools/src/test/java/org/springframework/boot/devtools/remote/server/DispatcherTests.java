/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.remote.server;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.core.Ordered;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

/**
 * Tests for {@link Dispatcher}.
 *
 * @author Phillip Webb
 */
@ExtendWith(MockitoExtension.class)
class DispatcherTests {

	@Mock
	private AccessManager accessManager;

	private final MockHttpServletResponse response = new MockHttpServletResponse();

	private final ServerHttpRequest serverRequest = new ServletServerHttpRequest(new MockHttpServletRequest());

	private final ServerHttpResponse serverResponse = new ServletServerHttpResponse(this.response);

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void accessManagerMustNotBeNull() {
		assertThatIllegalArgumentException().isThrownBy(() -> new Dispatcher(null, Collections.emptyList()))
			.withMessageContaining("'accessManager' must not be null");
	}

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void mappersMustNotBeNull() {
		assertThatIllegalArgumentException().isThrownBy(() -> new Dispatcher(this.accessManager, null))
			.withMessageContaining("'mappers' must not be null");
	}

	@Test
	void accessManagerVetoRequest() throws Exception {
		given(this.accessManager.isAllowed(any(ServerHttpRequest.class))).willReturn(false);
		HandlerMapper mapper = mock(HandlerMapper.class);
		Handler handler = mock(Handler.class);
		given(mapper.getHandler(any(ServerHttpRequest.class))).willReturn(handler);
		Dispatcher dispatcher = new Dispatcher(this.accessManager, Collections.singleton(mapper));
		dispatcher.handle(this.serverRequest, this.serverResponse);
		then(handler).shouldHaveNoInteractions();
		assertThat(this.response.getStatus()).isEqualTo(403);
	}

	@Test
	void accessManagerAllowRequest() throws Exception {
		given(this.accessManager.isAllowed(any(ServerHttpRequest.class))).willReturn(true);
		HandlerMapper mapper = mock(HandlerMapper.class);
		Handler handler = mock(Handler.class);
		given(mapper.getHandler(any(ServerHttpRequest.class))).willReturn(handler);
		Dispatcher dispatcher = new Dispatcher(this.accessManager, Collections.singleton(mapper));
		dispatcher.handle(this.serverRequest, this.serverResponse);
		then(handler).should().handle(this.serverRequest, this.serverResponse);
	}

	@Test
	void ordersMappers() throws Exception {
		HandlerMapper mapper1 = mock(HandlerMapper.class, withSettings().extraInterfaces(Ordered.class));
		HandlerMapper mapper2 = mock(HandlerMapper.class, withSettings().extraInterfaces(Ordered.class));
		given(((Ordered) mapper1).getOrder()).willReturn(1);
		given(((Ordered) mapper2).getOrder()).willReturn(2);
		List<HandlerMapper> mappers = Arrays.asList(mapper2, mapper1);
		Dispatcher dispatcher = new Dispatcher(AccessManager.PERMIT_ALL, mappers);
		dispatcher.handle(this.serverRequest, this.serverResponse);
		InOrder inOrder = inOrder(mapper1, mapper2);
		then(mapper1).should(inOrder).getHandler(this.serverRequest);
		then(mapper2).should(inOrder).getHandler(this.serverRequest);
	}

}
