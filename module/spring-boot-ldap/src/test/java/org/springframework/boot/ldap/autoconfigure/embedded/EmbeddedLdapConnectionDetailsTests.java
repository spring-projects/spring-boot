/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.ldap.autoconfigure.embedded;

import java.net.Inet6Address;
import java.net.InetAddress;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.ldap.autoconfigure.LdapProperties;
import org.springframework.boot.ssl.DefaultSslBundleRegistry;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link EmbeddedLdapConnectionDetails}.
 *
 * @author Moritz Halbritter
 * @author Wan bin yu
 */
class EmbeddedLdapConnectionDetailsTests {

	private final MockEnvironment environment = new MockEnvironment().withProperty("local.ldap.port", "12345");

	private final LdapProperties properties = new LdapProperties();

	private final EmbeddedLdapProperties embeddedProperties = new EmbeddedLdapProperties();

	@Test
	void shouldUseLdapUrlWhenEmbeddedSslIsNotEnabled() {
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://localhost:12345");
	}

	@Test
	void shouldUseLdapsUrlWhenEmbeddedSslIsEnabled() {
		this.embeddedProperties.getSsl().setBundle("server");
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldaps://localhost:12345");
	}

	@Test
	void shouldUseLocalhostUrlForWildcardAddresses() throws Exception {
		this.embeddedProperties.setAddress(InetAddress.getByName("0.0.0.0"));
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://localhost:12345");
		this.embeddedProperties.setAddress(InetAddress.getByName("::"));
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://localhost:12345");
	}

	@Test
	void shouldUseConfiguredLoopbackAddressInUrl() throws Exception {
		this.embeddedProperties.setAddress(InetAddress.getByName("127.0.0.1"));
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://127.0.0.1:12345");
		this.embeddedProperties.setAddress(InetAddress.getByName("::1"));
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://[0:0:0:0:0:0:0:1]:12345");
	}

	@Test
	void shouldUseConfiguredAddressInUrl() throws Exception {
		InetAddress address = InetAddress.getByName("192.0.2.10");
		this.embeddedProperties.setAddress(address);
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://192.0.2.10:12345");
	}

	@Test
	void shouldBracketIpv6AddressInUrl() throws Exception {
		InetAddress address = InetAddress.getByName("2001:db8::1");
		this.embeddedProperties.setAddress(address);
		assertThat(createConnectionDetails(null).getUrls())
			.containsExactly("ldap://[" + address.getHostAddress() + "]:12345");
	}

	@Test
	void shouldNotEncodeIpv6ZoneIdInUrl() throws Exception {
		InetAddress address = Inet6Address.getByAddress(null, InetAddress.getByName("fe80::1").getAddress(), 5);
		this.embeddedProperties.setAddress(address);
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://[fe80:0:0:0:0:0:0:1%5]:12345");
	}

	@Test
	void shouldIgnoreConfiguredUrls() {
		this.properties.setUrls(new String[] { "ldaps://ldap.example.com" });
		assertThat(createConnectionDetails(null).getUrls()).containsExactly("ldap://localhost:12345");
	}

	@Test
	void shouldUseEmbeddedCredentials() {
		this.embeddedProperties.getCredential().setUsername("uid=root");
		this.embeddedProperties.getCredential().setPassword("boot");
		this.properties.setUsername("uid=other");
		this.properties.setPassword("other");
		EmbeddedLdapConnectionDetails connectionDetails = createConnectionDetails(null);
		assertThat(connectionDetails.getUsername()).isEqualTo("uid=root");
		assertThat(connectionDetails.getPassword()).isEqualTo("boot");
	}

	@Test
	void shouldUseServerSslBundleWhenClientBundleIsNotSet() {
		SslBundle serverBundle = mock(SslBundle.class);
		SslBundles sslBundles = sslBundles("server", serverBundle);
		this.embeddedProperties.getSsl().setBundle("server");
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isSameAs(serverBundle);
	}

	@Test
	void shouldPreferServerSslBundleOverClientSslBundle() {
		SslBundle serverBundle = mock(SslBundle.class);
		DefaultSslBundleRegistry sslBundles = sslBundles("server", serverBundle);
		sslBundles.registerBundle("client", mock(SslBundle.class));
		this.embeddedProperties.getSsl().setBundle("server");
		this.properties.getSsl().setBundle("client");
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isSameAs(serverBundle);
	}

	@Test
	void shouldIgnoreClientSslBundleThatDoesNotExist() {
		SslBundle serverBundle = mock(SslBundle.class);
		SslBundles sslBundles = sslBundles("server", serverBundle);
		this.embeddedProperties.getSsl().setBundle("server");
		this.properties.getSsl().setBundle("does-not-exist");
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isSameAs(serverBundle);
	}

	@Test
	void shouldUseServerSslBundleWhenClientSslIsDisabled() {
		SslBundle serverBundle = mock(SslBundle.class);
		SslBundles sslBundles = sslBundles("server", serverBundle);
		this.embeddedProperties.getSsl().setBundle("server");
		this.properties.getSsl().setEnabled(false);
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isSameAs(serverBundle);
	}

	@Test
	void shouldNotUseSslBundleWhenEmbeddedSslIsDisabled() {
		SslBundles sslBundles = sslBundles("server", mock(SslBundle.class));
		this.embeddedProperties.getSsl().setBundle("server");
		this.embeddedProperties.getSsl().setEnabled(false);
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isNull();
	}

	@Test
	void shouldIgnoreClientSslBundleWhenEmbeddedSslIsDisabled() {
		SslBundles sslBundles = sslBundles("client", mock(SslBundle.class));
		this.properties.getSsl().setBundle("client");
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isNull();
	}

	@Test
	void shouldUseServerSslBundleWhenUrlsAreConfigured() {
		SslBundle serverBundle = mock(SslBundle.class);
		SslBundles sslBundles = sslBundles("server", serverBundle);
		this.embeddedProperties.getSsl().setBundle("server");
		this.properties.setUrls(new String[] { "ldap://ldap.example.com" });
		assertThat(createConnectionDetails(sslBundles).getSslBundle()).isSameAs(serverBundle);
	}

	@Test
	void shouldNotUseSslBundleWhenClientSslIsEnabledWithoutABundle() {
		this.properties.getSsl().setEnabled(true);
		assertThat(createConnectionDetails(null).getSslBundle()).isNull();
	}

	private DefaultSslBundleRegistry sslBundles(String name, SslBundle bundle) {
		return new DefaultSslBundleRegistry(name, bundle);
	}

	private EmbeddedLdapConnectionDetails createConnectionDetails(@Nullable SslBundles sslBundles) {
		return new EmbeddedLdapConnectionDetails(this.environment, this.properties, this.embeddedProperties,
				sslBundles);
	}

}
