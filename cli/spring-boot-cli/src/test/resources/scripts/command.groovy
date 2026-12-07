/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test.command

import java.util.Collection

class TestCommand implements Command {

	String name = "foo"

	String description = "My script command"

	String help = "No options"

	String usageHelp = "Not very useful"
	
	Collection<String> optionsHelp = ["No options"]
	
	boolean optionCommand = false

	void run(String... args) {
		println "Hello ${args[0]}"
	}

}
