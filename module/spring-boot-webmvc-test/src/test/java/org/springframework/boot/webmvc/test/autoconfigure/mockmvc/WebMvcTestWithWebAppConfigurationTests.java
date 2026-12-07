/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

import java.net.MalformedURLException;
import java.net.URL;

import jakarta.servlet.ServletContext;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.web.WebAppConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link WebMvcTest @WebMvcTest} when loading resources through the
 * {@link ServletContext} with {@link WebAppConfiguration @WebAppConfiguration}.
 *
 * @author Lorenzo Dee
 */
@WebMvcTest
@WebAppConfiguration("src/test/webapp")
class WebMvcTestWithWebAppConfigurationTests {

	@Autowired
	private ServletContext servletContext;

	@Test
	void whenBasePathIsCustomizedResourcesCanBeLoadedFromThatLocation() throws Exception {
		testResource("/inwebapp", "src/test/webapp");
		testResource("/inmetainfresources", "/META-INF/resources");
		testResource("/inresources", "/resources");
		testResource("/instatic", "/static");
		testResource("/inpublic", "/public");
	}

	private void testResource(String path, String expectedLocation) throws MalformedURLException {
		URL resource = this.servletContext.getResource(path);
		assertThat(resource).isNotNull();
		assertThat(resource.getPath()).contains(expectedLocation);
	}

}
