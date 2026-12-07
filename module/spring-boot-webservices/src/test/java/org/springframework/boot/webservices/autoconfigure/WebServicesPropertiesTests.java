/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.autoconfigure;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link WebServicesProperties}.
 *
 * @author Madhura Bhave
 */
class WebServicesPropertiesTests {

	private WebServicesProperties properties;

	@BeforeEach
	void setUp() {
		this.properties = new WebServicesProperties();
	}

	@Test
	void pathMustNotBeEmpty() {
		assertThatIllegalArgumentException().isThrownBy(() -> this.properties.setPath(""))
			.withMessageContaining("'path' must have length greater than 1");
	}

	@Test
	void pathMustHaveLengthGreaterThanOne() {
		assertThatIllegalArgumentException().isThrownBy(() -> this.properties.setPath("/"))
			.withMessageContaining("'path' must have length greater than 1");
	}

	@Test
	void customPathMustBeginWithASlash() {
		assertThatIllegalArgumentException().isThrownBy(() -> this.properties.setPath("custom"))
			.withMessageContaining("'path' must start with '/'");
	}

}
