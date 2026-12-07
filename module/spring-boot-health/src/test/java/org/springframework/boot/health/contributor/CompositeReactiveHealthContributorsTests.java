/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.contributor;

import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.health.contributor.ReactiveHealthContributors.Entry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link CompositeReactiveHealthContributors}.
 *
 * @author Phillip Webb
 */
class CompositeReactiveHealthContributorsTests {

	@Test
	void getContributorWhenManyReturnsFirstContributor() {
		ReactiveHealthIndicator a1 = mock(ReactiveHealthIndicator.class);
		CompositeReactiveHealthContributor c1 = CompositeReactiveHealthContributor.fromMap(Map.of("a", a1));
		ReactiveHealthIndicator a2 = mock(ReactiveHealthIndicator.class);
		CompositeReactiveHealthContributor c2 = CompositeReactiveHealthContributor.fromMap(Map.of("a", a2));
		ReactiveHealthContributors composite = ReactiveHealthContributors.of(c1, c2);
		assertThat(composite.getContributor("a")).isSameAs(a1);
	}

	@Test
	void getContributorWhenNoneReturnsNull() {
		ReactiveHealthIndicator a = mock(ReactiveHealthIndicator.class);
		ReactiveHealthContributors composite = ReactiveHealthContributors
			.of(CompositeReactiveHealthContributor.fromMap(Map.of("a", a)));
		assertThat(composite.getContributor("x")).isNull();
	}

	@Test
	void streamStreamsWithoutDuplicates() {
		ReactiveHealthIndicator a1 = mock(ReactiveHealthIndicator.class);
		CompositeReactiveHealthContributor c1 = CompositeReactiveHealthContributor.fromMap(Map.of("a", a1));
		ReactiveHealthIndicator a2 = mock(ReactiveHealthIndicator.class);
		CompositeReactiveHealthContributor c2 = CompositeReactiveHealthContributor.fromMap(Map.of("a", a2));
		ReactiveHealthIndicator b = mock(ReactiveHealthIndicator.class);
		CompositeReactiveHealthContributor c3 = CompositeReactiveHealthContributor.fromMap(Map.of("b", b));
		ReactiveHealthContributors composite = ReactiveHealthContributors.of(c1, c2, c3);
		assertThat(composite.stream()).containsExactly(new Entry("a", a1), new Entry("b", b));
	}

}
