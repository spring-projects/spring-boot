/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cli.command.shell;

import org.springframework.boot.cli.command.CommandException;

/**
 * Exception used to stop the {@link Shell}.
 *
 * @author Phillip Webb
 * @since 1.0.0
 */
public class ShellExitException extends CommandException {

	private static final long serialVersionUID = 1L;

	public ShellExitException() {
		super(Option.RETHROW);
	}

}
