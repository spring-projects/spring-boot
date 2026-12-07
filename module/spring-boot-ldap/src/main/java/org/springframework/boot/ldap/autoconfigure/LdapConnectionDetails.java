/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.ldap.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;

/**
 * Details required to establish a connection to an LDAP service.
 *
 * @author Philipp Kessler
 * @since 4.0.0
 */
public interface LdapConnectionDetails extends ConnectionDetails {

	/**
	 * LDAP URLs of the server.
	 * @return the LDAP URLs to use
	 */
	String[] getUrls();

	/**
	 * Base suffix from which all operations should originate.
	 * @return base suffix
	 */
	default @Nullable String getBase() {
		return null;
	}

	/**
	 * Login username of the server.
	 * @return login username
	 */
	default @Nullable String getUsername() {
		return null;
	}

	/**
	 * Login password of the server.
	 * @return login password
	 */
	default @Nullable String getPassword() {
		return null;
	}

}
