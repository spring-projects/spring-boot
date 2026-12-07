/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory.ContainerConnectionDetailsFactoriesRuntimeHints;

public final class ContainerConnectionDetailsFactoryHints {

	private ContainerConnectionDetailsFactoryHints() {
	}

	public static RuntimeHints getRegisteredHints(ClassLoader classLoader) {
		RuntimeHints hints = new RuntimeHints();
		new ContainerConnectionDetailsFactoriesRuntimeHints().registerHints(hints, classLoader);
		return hints;
	}

}
