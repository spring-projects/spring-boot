/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.context.properties;

import java.security.Principal;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.context.properties.ConfigurationPropertiesReportEndpoint.ConfigurationPropertiesDescriptor;
import org.springframework.boot.actuate.endpoint.SecurityContext;
import org.springframework.boot.actuate.endpoint.Show;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ConfigurationPropertiesReportEndpointWebExtension}.
 *
 * @author Madhura Bhave
 */
class ConfigurationPropertiesReportEndpointWebExtensionTests {

	private @Nullable ConfigurationPropertiesReportEndpointWebExtension webExtension;

	private ConfigurationPropertiesReportEndpoint delegate;

	@BeforeEach
	void setup() {
		this.delegate = mock(ConfigurationPropertiesReportEndpoint.class);
	}

	@Test
	void whenShowValuesIsNever() {
		this.webExtension = new ConfigurationPropertiesReportEndpointWebExtension(this.delegate, Show.NEVER,
				Collections.emptySet());
		this.webExtension.configurationProperties(SecurityContext.NONE);
		then(this.delegate).should().getConfigurationProperties(false);
		verifyPrefixed(SecurityContext.NONE, false);
	}

	@Test
	void whenShowValuesIsAlways() {
		this.webExtension = new ConfigurationPropertiesReportEndpointWebExtension(this.delegate, Show.ALWAYS,
				Collections.emptySet());
		this.webExtension.configurationProperties(SecurityContext.NONE);
		then(this.delegate).should().getConfigurationProperties(true);
		verifyPrefixed(SecurityContext.NONE, true);
	}

	@Test
	void whenShowValuesIsWhenAuthorizedAndSecurityContextIsAuthorized() {
		SecurityContext securityContext = mock(SecurityContext.class);
		given(securityContext.getPrincipal()).willReturn(mock(Principal.class));
		this.webExtension = new ConfigurationPropertiesReportEndpointWebExtension(this.delegate, Show.WHEN_AUTHORIZED,
				Collections.emptySet());
		this.webExtension.configurationProperties(securityContext);
		then(this.delegate).should().getConfigurationProperties(true);
		verifyPrefixed(securityContext, true);

	}

	@Test
	void whenShowValuesIsWhenAuthorizedAndSecurityContextIsNotAuthorized() {
		SecurityContext securityContext = mock(SecurityContext.class);
		this.webExtension = new ConfigurationPropertiesReportEndpointWebExtension(this.delegate, Show.WHEN_AUTHORIZED,
				Collections.emptySet());
		this.webExtension.configurationProperties(securityContext);
		then(this.delegate).should().getConfigurationProperties(false);
		verifyPrefixed(securityContext, false);
	}

	private void verifyPrefixed(SecurityContext securityContext, boolean showUnsanitized) {
		given(this.delegate.getConfigurationProperties("test", showUnsanitized))
			.willReturn(new ConfigurationPropertiesDescriptor(Collections.emptyMap()));
		assertThat(this.webExtension).isNotNull();
		this.webExtension.configurationPropertiesWithPrefix(securityContext, "test");
		then(this.delegate).should().getConfigurationProperties("test", showUnsanitized);
	}

}
