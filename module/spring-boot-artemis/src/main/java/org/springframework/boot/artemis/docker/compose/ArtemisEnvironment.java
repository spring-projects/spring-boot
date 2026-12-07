/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.artemis.docker.compose;

import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Artemis environment details.
 *
 * @author Eddú Meléndez
 * @author Moritz Halbritter
 */
class ArtemisEnvironment {

	private final @Nullable String user;

	private final @Nullable String password;

	ArtemisEnvironment(Map<String, @Nullable String> env) {
		this.user = env.get("ARTEMIS_USER");
		this.password = env.get("ARTEMIS_PASSWORD");
	}

	@Nullable String getUser() {
		return this.user;
	}

	@Nullable String getPassword() {
		return this.password;
	}

}
