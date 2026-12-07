/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.security.oauth2.server.authorization.autoconfigure.servlet;

import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link OAuth2AuthorizationServerJwtAutoConfiguration}.
 *
 * @author Steve Riesenberg
 */
class OAuth2AuthorizationServerJwtAutoConfigurationTests {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(OAuth2AuthorizationServerJwtAutoConfiguration.class));

	@Test
	void autoConfigurationConditionalOnClassOAuth2Authorization() {
		this.contextRunner.withClassLoader(new FilteredClassLoader(OAuth2Authorization.class))
			.run((context) -> assertThat(context).doesNotHaveBean(OAuth2AuthorizationServerJwtAutoConfiguration.class));
	}

	@Test
	void autoConfigurationConditionalOnClassJWKSource() {
		this.contextRunner.withClassLoader(new FilteredClassLoader(JWKSource.class))
			.run((context) -> assertThat(context).doesNotHaveBean(OAuth2AuthorizationServerJwtAutoConfiguration.class));
	}

	@Test
	void jwtDecoderConditionalOnClassJwtDecoder() {
		this.contextRunner.withClassLoader(new FilteredClassLoader(JwtDecoder.class))
			.run((context) -> assertThat(context).hasSingleBean(OAuth2AuthorizationServerJwtAutoConfiguration.class)
				.doesNotHaveBean("jwtDecoder"));
	}

	@Test
	void jwtConfigurationConfiguresJwtDecoderWithGeneratedKey() {
		this.contextRunner.run((context) -> {
			assertThat(context).hasBean("jwtDecoder");
			assertThat(context.getBean("jwtDecoder")).isInstanceOf(NimbusJwtDecoder.class);
			assertThat(context).hasBean("jwkSource");
			assertThat(context.getBean("jwkSource")).isInstanceOf(ImmutableJWKSet.class);
		});
	}

	@Test
	void jwtDecoderBacksOffWhenBeanPresent() {
		this.contextRunner.withUserConfiguration(TestJwtDecoderConfiguration.class).run((context) -> {
			assertThat(context).hasBean("jwtDecoder");
			assertThat(context.getBean("jwtDecoder")).isNotInstanceOf(NimbusJwtDecoder.class);
			assertThat(context).hasBean("jwkSource");
			assertThat(context.getBean("jwkSource")).isInstanceOf(ImmutableJWKSet.class);
		});
	}

	@Test
	void jwkSourceBacksOffWhenBeanPresent() {
		this.contextRunner.withUserConfiguration(TestJwkSourceConfiguration.class).run((context) -> {
			assertThat(context).hasBean("jwtDecoder");
			assertThat(context.getBean("jwtDecoder")).isInstanceOf(NimbusJwtDecoder.class);
			assertThat(context).hasBean("jwkSource");
			assertThat(context.getBean("jwkSource")).isNotInstanceOf(ImmutableJWKSet.class);
		});
	}

	@Configuration
	static class TestJwtDecoderConfiguration {

		@Bean
		JwtDecoder jwtDecoder() {
			return mock(JwtDecoder.class);
		}

	}

	@Configuration
	static class TestJwkSourceConfiguration {

		@Bean
		JWKSource<SecurityContext> jwkSource() {
			return (jwkSelector, context) -> null;
		}

	}

}
