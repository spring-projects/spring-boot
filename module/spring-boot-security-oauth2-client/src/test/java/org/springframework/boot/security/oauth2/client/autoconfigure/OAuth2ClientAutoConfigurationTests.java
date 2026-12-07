/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.security.oauth2.client.autoconfigure;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link OAuth2ClientAutoConfiguration}.
 *
 * @author Madhura Bhave
 * @author Andy Wilkinson
 */
class OAuth2ClientAutoConfigurationTests {

	private static final String REGISTRATION_PREFIX = "spring.security.oauth2.client.registration";

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(OAuth2ClientAutoConfiguration.class));

	@Test
	void beansShouldNotBeCreatedWhenPropertiesAbsent() {
		this.contextRunner.run((context) -> assertThat(context).doesNotHaveBean(ClientRegistrationRepository.class)
			.doesNotHaveBean(OAuth2AuthorizedClientService.class));
	}

	@Test
	void beansAreCreatedWhenPropertiesPresent() {
		this.contextRunner
			.withPropertyValues(REGISTRATION_PREFIX + ".foo.client-id=abcd",
					REGISTRATION_PREFIX + ".foo.client-secret=secret", REGISTRATION_PREFIX + ".foo.provider=github")
			.run((context) -> {
				assertThat(context).hasSingleBean(ClientRegistrationRepository.class);
				assertThat(context).hasSingleBean(OAuth2AuthorizedClientService.class);
				ClientRegistrationRepository repository = context.getBean(ClientRegistrationRepository.class);
				ClientRegistration registration = repository.findByRegistrationId("foo");
				assertThat(registration).isNotNull();
				assertThat(registration.getClientSecret()).isEqualTo("secret");
			});
	}

	@Test
	void clientServiceBeanIsConditionalOnMissingBean() {
		this.contextRunner
			.withBean("testAuthorizedClientService", OAuth2AuthorizedClientService.class,
					() -> mock(OAuth2AuthorizedClientService.class))
			.run((context) -> {
				assertThat(context).hasSingleBean(OAuth2AuthorizedClientService.class);
				assertThat(context).hasBean("testAuthorizedClientService");
			});
	}

	@Test
	void clientServiceBeanIsCreatedWithUserDefinedClientRegistrationRepository() {
		this.contextRunner
			.withBean(ClientRegistrationRepository.class,
					() -> new InMemoryClientRegistrationRepository(getClientRegistration("test", "test")))
			.run((context) -> assertThat(context).hasSingleBean(OAuth2AuthorizedClientService.class));
	}

	@Test
	void propertiesBeanIsCreatedWithUserDefinedClientRegistrationRepository() {
		this.contextRunner
			.withPropertyValues(REGISTRATION_PREFIX + ".foo.client-id=abcd",
					REGISTRATION_PREFIX + ".foo.client-secret=secret", REGISTRATION_PREFIX + ".foo.provider=github")
			.withBean(ClientRegistrationRepository.class,
					() -> new InMemoryClientRegistrationRepository(getClientRegistration("test", "test")))
			.run((context) -> {
				assertThat(context).hasSingleBean(OAuth2ClientProperties.class);
				assertThat(context).hasSingleBean(OAuth2AuthorizedClientService.class);
			});
	}

	@Test
	void propertiesAreValidatedWithUserDefinedClientRegistrationRepository() {
		this.contextRunner
			.withPropertyValues(REGISTRATION_PREFIX + ".foo.client-secret=secret",
					REGISTRATION_PREFIX + ".foo.provider=github")
			.withBean(ClientRegistrationRepository.class,
					() -> new InMemoryClientRegistrationRepository(getClientRegistration("test", "test")))
			.run((context) -> assertThat(context).getFailure()
				.rootCause()
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("Client id of registration 'foo' must not be empty."));
	}

	private ClientRegistration getClientRegistration(String id, String userInfoUri) {
		ClientRegistration.Builder builder = ClientRegistration.withRegistrationId(id);
		builder.clientName("foo")
			.clientId("foo")
			.clientAuthenticationMethod(
					org.springframework.security.oauth2.core.ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
			.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
			.scope("read")
			.clientSecret("secret")
			.redirectUri("https://redirect-uri.com")
			.authorizationUri("https://authorization-uri.com")
			.tokenUri("https://token-uri.com")
			.userInfoUri(userInfoUri)
			.userNameAttributeName("login");
		return builder.build();
	}

}
