/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.ldap.autoconfigure.embedded;

import java.net.Inet6Address;
import java.net.InetAddress;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.ldap.autoconfigure.LdapConnectionDetails;
import org.springframework.boot.ldap.autoconfigure.LdapProperties;
import org.springframework.boot.ldap.autoconfigure.embedded.EmbeddedLdapProperties.Ssl;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.core.env.Environment;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * {@link LdapConnectionDetails} for the embedded LDAP server. Everything that describes
 * the connection comes from {@code spring.ldap.embedded}, as only the server can decide
 * what a connection to it looks like: the URL from the address and port it is listening
 * on and its SSL configuration, the credentials from
 * {@code spring.ldap.embedded.credential}. The equivalent client properties,
 * {@code spring.ldap.urls}, {@code spring.ldap.username}, {@code spring.ldap.password}
 * and {@code spring.ldap.ssl}, are ignored, so a configuration meant for production does
 * not have to be unset to run against the embedded server.
 *
 * @author Moritz Halbritter
 * @author Stephane Nicoll
 */
class EmbeddedLdapConnectionDetails implements LdapConnectionDetails {

	private static final String SOCKET_FACTORY_ENV_KEY = "java.naming.ldap.factory.socket";

	private final Environment environment;

	private final LdapProperties properties;

	private final EmbeddedLdapProperties embeddedProperties;

	private final @Nullable SslBundles sslBundles;

	EmbeddedLdapConnectionDetails(Environment environment, LdapProperties properties,
			EmbeddedLdapProperties embeddedProperties, @Nullable SslBundles sslBundles) {
		this.environment = environment;
		this.properties = properties;
		this.embeddedProperties = embeddedProperties;
		this.sslBundles = sslBundles;
	}

	@Override
	public String[] getUrls() {
		String protocol = this.embeddedProperties.getSsl().isEnabled() ? "ldaps" : "ldap";
		String port = this.environment.getRequiredProperty("local.ldap.port");
		return new String[] { protocol + "://" + getHost() + ":" + port };
	}

	private String getHost() {
		InetAddress address = this.embeddedProperties.getAddress();
		if (address == null || address.isAnyLocalAddress()) {
			return "localhost";
		}
		String hostAddress = address.getHostAddress();
		return (address instanceof Inet6Address) ? "[" + hostAddress + "]" : hostAddress;
	}

	@Override
	public @Nullable String getBase() {
		return this.properties.getBase();
	}

	@Override
	public @Nullable String getUsername() {
		return hasCredential() ? this.embeddedProperties.getCredential().getUsername() : null;
	}

	@Override
	public @Nullable String getPassword() {
		return hasCredential() ? this.embeddedProperties.getCredential().getPassword() : null;
	}

	private boolean hasCredential() {
		return StringUtils.hasText(this.embeddedProperties.getCredential().getUsername())
				&& StringUtils.hasText(this.embeddedProperties.getCredential().getPassword());
	}

	@Override
	public @Nullable SslBundle getSslBundle() {
		Ssl serverSsl = this.embeddedProperties.getSsl();
		if (!serverSsl.isEnabled()) {
			return null;
		}
		String bundle = serverSsl.getBundle();
		if (bundle == null) {
			return null;
		}
		assertNoSocketFactoryInBaseEnvironment();
		Assert.notNull(this.sslBundles, "SSL bundle name has been set but no SSL bundles found in context");
		return this.sslBundles.getBundle(bundle);
	}

	/**
	 * Rejects a socket factory in the base environment that the SSL bundle's socket
	 * factory would replace, as both come from properties and so contradict each other.
	 * Called only when a bundle is actually used, as nothing is replaced otherwise.
	 */
	private void assertNoSocketFactoryInBaseEnvironment() {
		Assert.state(!this.properties.getBaseEnvironment().containsKey(SOCKET_FACTORY_ENV_KEY),
				() -> "SSL bundle has been configured but '" + SOCKET_FACTORY_ENV_KEY
						+ "' has also been set in the base environment. Use either an SSL bundle or your own socket factory, not both");
	}

}
