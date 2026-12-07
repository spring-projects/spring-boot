/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link UnsupportedConfigDataLocationException}.
 *
 * @author Phillip Webb
 * @author Madhura Bhave
 */
class UnsupportedConfigDataLocationExceptionTests {

	@Test
	void createSetsMessage() {
		UnsupportedConfigDataLocationException exception = new UnsupportedConfigDataLocationException(
				ConfigDataLocation.of("test"));
		assertThat(exception).hasMessage("Unsupported config data location 'test'");
	}

	@Test
	void getLocationReturnsLocation() {
		ConfigDataLocation location = ConfigDataLocation.of("test");
		UnsupportedConfigDataLocationException exception = new UnsupportedConfigDataLocationException(location);
		assertThat(exception.getLocation()).isEqualTo(location);
	}

}
