/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.container;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * A {@link GenericContainer} for Zipkin.
 *
 * @author Phillip Webb
 */
public class ZipkinContainer extends GenericContainer<ZipkinContainer> {

	public ZipkinContainer(DockerImageName dockerImageName) {
		super(dockerImageName);
		withExposedPorts(9411);
	}

}
