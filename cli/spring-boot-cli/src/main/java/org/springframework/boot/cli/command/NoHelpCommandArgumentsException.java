/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cli.command;

/**
 * Exception used to when the help command is called without arguments.
 *
 * @author Phillip Webb
 * @since 1.0.0
 */
public class NoHelpCommandArgumentsException extends CommandException {

	private static final long serialVersionUID = 1L;

	public NoHelpCommandArgumentsException() {
		super(Option.SHOW_USAGE, Option.HIDE_MESSAGE);
	}

}
