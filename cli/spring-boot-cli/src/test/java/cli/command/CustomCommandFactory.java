/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package cli.command;

import java.util.Collection;
import java.util.Collections;

import org.springframework.boot.cli.command.Command;
import org.springframework.boot.cli.command.CommandFactory;

/**
 * @author Dave Syer
 */
public class CustomCommandFactory implements CommandFactory {

	@Override
	public Collection<Command> getCommands() {
		return Collections.singleton(new CustomCommand());
	}

}
