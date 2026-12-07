/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * A {@link GenericContainer} for Docker Registry.
 *
 * @author Phillip Webb
 */
public class RegistryContainer extends GenericContainer<RegistryContainer> {

	public RegistryContainer(DockerImageName dockerImageName) {
		super(dockerImageName);
		addExposedPorts(5000);
		addEnv("SERVER_NAME", "localhost");
	}

}
