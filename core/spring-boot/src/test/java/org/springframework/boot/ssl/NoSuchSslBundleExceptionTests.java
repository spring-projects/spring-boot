/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.ssl;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link NoSuchSslBundleException}.
 *
 * @author Phillip Webb
 */
class NoSuchSslBundleExceptionTests {

	@Test
	void createCreatesException() {
		Throwable cause = new RuntimeException();
		NoSuchSslBundleException exception = new NoSuchSslBundleException("name", "badness", cause);
		assertThat(exception).hasMessage("badness").hasCause(cause);
		assertThat(exception.getBundleName()).isEqualTo("name");
	}

}
