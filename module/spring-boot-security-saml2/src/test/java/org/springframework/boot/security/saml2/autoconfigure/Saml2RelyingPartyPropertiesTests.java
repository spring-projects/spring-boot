/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.security.saml2.autoconfigure;

import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.boot.security.saml2.autoconfigure.Saml2RelyingPartyProperties.Registration;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;
import org.springframework.security.saml2.provider.service.registration.Saml2MessageBinding;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Saml2RelyingPartyProperties}.
 *
 * @author Madhura Bhave
 * @author Lasse Wulff
 */
class Saml2RelyingPartyPropertiesTests {

	private final Saml2RelyingPartyProperties properties = new Saml2RelyingPartyProperties();

	@Test
	void customizeSsoUrl() {
		bind("spring.security.saml2.relyingparty.registration.simplesamlphp.assertingparty.single-sign-on.url",
				"https://simplesaml-for-spring-saml/SSOService.php");
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getAssertingparty().getSinglesignon().getUrl())
			.isEqualTo("https://simplesaml-for-spring-saml/SSOService.php");
	}

	@Test
	void customizeSsoBinding() {
		bind("spring.security.saml2.relyingparty.registration.simplesamlphp.assertingparty.single-sign-on.binding",
				"post");
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getAssertingparty().getSinglesignon().getBinding()).isEqualTo(Saml2MessageBinding.POST);
	}

	@Test
	void customizeSsoSignRequests() {
		bind("spring.security.saml2.relyingparty.registration.simplesamlphp.assertingparty.single-sign-on.sign-request",
				"false");
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getAssertingparty().getSinglesignon().getSignRequest()).isFalse();
	}

	@Test
	void customizeRelyingPartyEntityId() {
		bind("spring.security.saml2.relyingparty.registration.simplesamlphp.entity-id",
				"{baseUrl}/saml2/custom-entity-id");
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getEntityId()).isEqualTo("{baseUrl}/saml2/custom-entity-id");
	}

	@Test
	void customizeRelyingPartyEntityIdDefaultsToServiceProviderMetadata() {
		assertThat(RelyingPartyRegistration.withRegistrationId("id")).extracting("entityId")
			.isEqualTo(new Saml2RelyingPartyProperties.Registration().getEntityId());
	}

	@Test
	void customizeAssertingPartyMetadataUri() {
		bind("spring.security.saml2.relyingparty.registration.simplesamlphp.assertingparty.metadata-uri",
				"https://idp.example.org/metadata");
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getAssertingparty().getMetadataUri()).isEqualTo("https://idp.example.org/metadata");
	}

	@Test
	void customizeSsoSignRequestsIsNullByDefault() {
		this.properties.getRegistration().put("simplesamlphp", new Saml2RelyingPartyProperties.Registration());
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getAssertingparty().getSinglesignon().getSignRequest()).isNull();
	}

	@Test
	void customizeNameIdFormat() {
		bind("spring.security.saml2.relyingparty.registration.simplesamlphp.name-id-format", "sampleNameIdFormat");
		Registration registration = this.properties.getRegistration().get("simplesamlphp");
		assertThat(registration).isNotNull();
		assertThat(registration.getNameIdFormat()).isEqualTo("sampleNameIdFormat");
	}

	private void bind(String name, String value) {
		bind(Collections.singletonMap(name, value));
	}

	private void bind(Map<String, String> map) {
		ConfigurationPropertySource source = new MapConfigurationPropertySource(map);
		new Binder(source).bind("spring.security.saml2.relyingparty", Bindable.ofInstance(this.properties));
	}

}
