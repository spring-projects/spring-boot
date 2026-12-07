/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.lifecycle;

import org.junit.jupiter.api.Test;

import org.springframework.boot.docker.compose.core.RunningService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ServiceNotReadyException}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class ServiceNotReadyExceptionTests {

	@Test
	void getServiceReturnsService() {
		RunningService service = mock(RunningService.class);
		ServiceNotReadyException exception = new ServiceNotReadyException(service, "fail");
		assertThat(exception.getService()).isEqualTo(service);
	}

}
