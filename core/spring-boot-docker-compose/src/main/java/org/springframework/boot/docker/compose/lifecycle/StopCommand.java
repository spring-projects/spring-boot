/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docker.compose.lifecycle;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.docker.compose.core.DockerCompose;

/**
 * Command used to stop Docker Compose.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @since 3.1.0
 */
public enum StopCommand {

	/**
	 * Stop using {@code docker compose down}.
	 */
	DOWN(DockerCompose::down),

	/**
	 * Stop using {@code docker compose stop}.
	 */
	STOP(DockerCompose::stop);

	private final Command command;

	StopCommand(Command command) {
		this.command = command;
	}

	void applyTo(DockerCompose dockerCompose, Duration timeout, List<String> arguments) {
		this.command.applyTo(dockerCompose, timeout, arguments);
	}

	@FunctionalInterface
	private interface Command {

		void applyTo(DockerCompose dockerCompose, Duration timeout, List<String> arguments);

	}

}
