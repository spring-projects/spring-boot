/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * A {@link GenericContainer} for Redis Stack Server.
 *
 * @author Andy Wilkinson
 * @author Madhura Bhave
 */
public class RedisStackServerContainer extends GenericContainer<RedisStackServerContainer> {

	public RedisStackServerContainer(DockerImageName dockerImageName) {
		super(dockerImageName);
		addExposedPorts(6379);
	}

}
