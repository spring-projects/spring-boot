/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.web.exchanges;

import java.security.Principal;
import java.util.List;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link InMemoryHttpExchangeRepository}.
 *
 * @author Dave Syer
 * @author Andy Wilkinson
 */
class InMemoryHttpExchangeRepositoryTests {

	private static final Supplier<@Nullable Principal> NO_PRINCIPAL = () -> null;

	private static final Supplier<@Nullable String> NO_SESSION_ID = () -> null;

	private final InMemoryHttpExchangeRepository repository = new InMemoryHttpExchangeRepository();

	@Test
	void adWhenHasLimitedCapacityRestrictsSize() {
		this.repository.setCapacity(2);
		this.repository.add(createHttpExchange("GET"));
		this.repository.add(createHttpExchange("POST"));
		this.repository.add(createHttpExchange("DELETE"));
		List<HttpExchange> exchanges = this.repository.findAll();
		assertThat(exchanges).hasSize(2);
		assertThat(exchanges.get(0).getRequest().getMethod()).isEqualTo("DELETE");
		assertThat(exchanges.get(1).getRequest().getMethod()).isEqualTo("POST");
	}

	@Test
	void addWhenReverseFalseReturnsInCorrectOrder() {
		this.repository.setReverse(false);
		this.repository.setCapacity(2);
		this.repository.add(createHttpExchange("GET"));
		this.repository.add(createHttpExchange("POST"));
		this.repository.add(createHttpExchange("DELETE"));
		List<HttpExchange> exchanges = this.repository.findAll();
		assertThat(exchanges).hasSize(2);
		assertThat(exchanges.get(0).getRequest().getMethod()).isEqualTo("POST");
		assertThat(exchanges.get(1).getRequest().getMethod()).isEqualTo("DELETE");
	}

	@Test
	void changingReverseReordersStoredExchangesAndEvictsOldestFirst() {
		HttpExchange first = createHttpExchange("GET");
		HttpExchange second = createHttpExchange("POST");
		HttpExchange third = createHttpExchange("DELETE");
		this.repository.setCapacity(2);
		this.repository.add(first);
		this.repository.add(second);
		this.repository.setReverse(false);
		assertThat(this.repository.findAll()).containsExactly(first, second);
		this.repository.add(third);
		assertThat(this.repository.findAll()).containsExactly(second, third);
		this.repository.setReverse(true);
		assertThat(this.repository.findAll()).containsExactly(third, second);
		this.repository.setReverse(true);
		assertThat(this.repository.findAll()).containsExactly(third, second);
	}

	private HttpExchange createHttpExchange(String method) {
		RecordableHttpRequest request = mock(RecordableHttpRequest.class);
		given(request.getMethod()).willReturn(method);
		RecordableHttpResponse response = mock(RecordableHttpResponse.class);
		return HttpExchange.start(request).finish(response, NO_PRINCIPAL, NO_SESSION_ID);
	}

}
