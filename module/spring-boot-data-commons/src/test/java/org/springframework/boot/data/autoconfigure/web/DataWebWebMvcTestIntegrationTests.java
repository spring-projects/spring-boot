/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.autoconfigure.web;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.data.autoconfigure.web.DataWebWebMvcTestIntegrationTests.PageableController;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Spring Data Web and {@link WebMvcTest @WebMvcTest}.
 *
 * @author Andy Wilkinson
 */
@WebMvcTest
@Import(PageableController.class)
class DataWebWebMvcTestIntegrationTests {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void shouldSupportPageable() {
		assertThat(this.mvc.get().uri("/paged").param("page", "2").param("size", "42")).hasStatusOk()
			.hasBodyTextEqualTo("2:42");
	}

	@RestController
	@SpringBootConfiguration
	static class PageableController {

		@GetMapping("/paged")
		String paged(Pageable pageable) {
			return String.format("%s:%s", pageable.getPageNumber(), pageable.getPageSize());
		}

	}

}
