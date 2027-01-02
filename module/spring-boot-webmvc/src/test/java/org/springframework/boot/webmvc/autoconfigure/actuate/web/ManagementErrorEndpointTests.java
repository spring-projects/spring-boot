/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.autoconfigure.actuate.web;

import java.util.Collections;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.web.ErrorProperties;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.error.ErrorAttributeOptions.KeyFormat;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.boot.webmvc.error.ErrorAttributes;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * Tests for {@link ManagementErrorEndpoint}.
 *
 * @author Scott Frederick
 * @author Jashanpreet Singh
 */
class ManagementErrorEndpointTests {

	private final ErrorAttributes errorAttributes = new DefaultErrorAttributes();

	private final ErrorProperties errorProperties = new ErrorProperties();

	private final MockHttpServletRequest request = new MockHttpServletRequest();

	@BeforeEach
	void setUp() {
		this.request.setAttribute("jakarta.servlet.error.exception", new RuntimeException("test exception"));
	}

	@Test
	void errorResponseNeverDetails() {
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(this.errorAttributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(new MockHttpServletRequest()));
		assertThat(response).doesNotContainKey("message");
		assertThat(response).doesNotContainKey("trace");
	}

	@Test
	void errorResponseUsesConfiguredKeyFormat() {
		this.errorProperties.setKeyFormat(KeyFormat.SNAKE_CASE);
		this.request.setAttribute("jakarta.servlet.error.status_code", 500);
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(this.errorAttributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(this.request));
		assertThat(response).containsEntry("status", 500);
		assertThat(response).containsKey("timestamp");
	}

	@Test
	void errorResponseAlwaysDetails() {
		this.errorProperties.setIncludeStacktrace(ErrorProperties.IncludeAttribute.ALWAYS);
		this.errorProperties.setIncludeMessage(ErrorProperties.IncludeAttribute.ALWAYS);
		this.request.addParameter("trace", "false");
		this.request.addParameter("message", "false");
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(this.errorAttributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(this.request));
		assertThat(response).containsEntry("message", "test exception");
		assertThat(response).hasEntrySatisfying("trace",
				(value) -> assertThat(value).asString().startsWith("java.lang.RuntimeException: test exception"));
	}

	@Test
	void errorResponseParamsAbsent() {
		this.errorProperties.setIncludeStacktrace(ErrorProperties.IncludeAttribute.ON_PARAM);
		this.errorProperties.setIncludeMessage(ErrorProperties.IncludeAttribute.ON_PARAM);
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(this.errorAttributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(this.request));
		assertThat(response).doesNotContainKey("message");
		assertThat(response).doesNotContainKey("trace");
	}

	@Test
	void errorResponseParamsTrue() {
		this.errorProperties.setIncludeStacktrace(ErrorProperties.IncludeAttribute.ON_PARAM);
		this.errorProperties.setIncludeMessage(ErrorProperties.IncludeAttribute.ON_PARAM);
		this.request.addParameter("trace", "true");
		this.request.addParameter("message", "true");
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(this.errorAttributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(this.request));
		assertThat(response).containsEntry("message", "test exception");
		assertThat(response).hasEntrySatisfying("trace",
				(value) -> assertThat(value).asString().startsWith("java.lang.RuntimeException: test exception"));
	}

	@Test
	void errorResponseParamsFalse() {
		this.errorProperties.setIncludeStacktrace(ErrorProperties.IncludeAttribute.ON_PARAM);
		this.errorProperties.setIncludeMessage(ErrorProperties.IncludeAttribute.ON_PARAM);
		this.request.addParameter("trace", "false");
		this.request.addParameter("message", "false");
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(this.errorAttributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(this.request));
		assertThat(response).doesNotContainKey("message");
		assertThat(response).doesNotContainKey("trace");
	}

	@Test
	void errorResponseWithCustomErrorAttributesUsingDeprecatedApi() {
		ErrorAttributes attributes = new ErrorAttributes() {

			@Override
			public Map<String, @Nullable Object> getErrorAttributes(WebRequest webRequest,
					ErrorAttributeOptions options) {
				return Collections.singletonMap("message", "An error occurred");
			}

			@Override
			public @Nullable Throwable getError(WebRequest webRequest) {
				return null;
			}

		};
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(attributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(new MockHttpServletRequest()));
		assertThat(response).containsExactly(entry("message", "An error occurred"));
	}

	@Test
	void errorResponseWithDefaultErrorAttributesSubclassUsingDelegation() {
		ErrorAttributes attributes = new DefaultErrorAttributes() {

			@Override
			public Map<String, @Nullable Object> getErrorAttributes(WebRequest webRequest,
					ErrorAttributeOptions options) {
				Map<String, @Nullable Object> response = super.getErrorAttributes(webRequest, options);
				response.put("error", "custom error");
				response.put("custom", "value");
				response.remove("path");
				return response;
			}

		};
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(attributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(new MockHttpServletRequest()));
		assertThat(response).containsEntry("error", "custom error");
		assertThat(response).containsEntry("custom", "value");
		assertThat(response).doesNotContainKey("path");
		assertThat(response).containsKey("timestamp");
	}

	@Test
	void errorResponseWithDefaultErrorAttributesSubclassWithoutDelegation() {
		ErrorAttributes attributes = new DefaultErrorAttributes() {

			@Override
			public Map<String, @Nullable Object> getErrorAttributes(WebRequest webRequest,
					ErrorAttributeOptions options) {
				return Collections.singletonMap("error", "custom error");
			}

		};
		ManagementErrorEndpoint endpoint = new ManagementErrorEndpoint(attributes, this.errorProperties);
		Map<String, @Nullable Object> response = endpoint.invoke(new ServletWebRequest(new MockHttpServletRequest()));
		assertThat(response).containsExactly(entry("error", "custom error"));
	}

}
