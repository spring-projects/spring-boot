/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import java.util.function.Consumer;

/**
 * Helper for empty functional interfaces.
 *
 * @author Phillip Webb
 */
final class Empty {

	private static final Consumer<?> EMPTY_CUSTOMIZER = (t) -> {
	};

	private Empty() {
	}

	@SuppressWarnings("unchecked")
	static <T> Consumer<T> consumer() {
		return (Consumer<T>) EMPTY_CUSTOMIZER;
	}

}
