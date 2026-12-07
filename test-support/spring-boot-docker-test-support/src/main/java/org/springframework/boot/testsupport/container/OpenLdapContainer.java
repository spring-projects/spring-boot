/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * A {@link GenericContainer} for OpenLDAP.
 *
 * @author Philipp Kessler
 */
public class OpenLdapContainer extends GenericContainer<OpenLdapContainer> {

	private static final int DEFAULT_LDAP_PORT = 389;

	public OpenLdapContainer(DockerImageName dockerImageName) {
		super(dockerImageName);
		addExposedPorts(DEFAULT_LDAP_PORT);
	}

}
