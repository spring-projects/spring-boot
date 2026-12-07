/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link WebMvcTest @WebMvcTest} to validate {@link JacksonComponent} beans are
 * discovered.
 *
 * @author Stephane Nicoll
 */
@WebMvcTest(controllers = ExampleController2.class)
class WebMvcTestJacksonComponentIntegrationTests {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void shouldFindJacksonComponent() {
		assertThat(this.mvc.post().uri("/two/1234abcd")).hasStatusOk().bodyJson().isLenientlyEqualTo("""
				{ "identifier": "1234abcd" }
				""");
	}

}
