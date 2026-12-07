/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client.reactive;

import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test customizer that can assert that it has been called.
 *
 * @param <T> type being customized
 * @author Phillip Webb
 */
class TestCustomizer<T> implements Consumer<T> {

	private boolean called;

	@Override
	public void accept(T t) {
		this.called = true;
	}

	void assertCalled() {
		assertThat(this.called).isTrue();
	}

}
