/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.http.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link FilteredHostException}.
 *
 * @author Phillip Webb
 */
class FilteredHostExceptionTests {

	@Test
	void create() {
		InetAddressFilter matcher = (address) -> false;
		FilteredHostException exception = new FilteredHostException("localhost", matcher);
		assertThat(exception).hasMessage("Filtered host 'localhost'");
		assertThat(exception.getHost()).isEqualTo("localhost");
		assertThat(exception.getFilter()).isSameAs(matcher);
	}

}
