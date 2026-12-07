/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

command("foo") {
	options {
		option "foo", "Some foo description" withOptionalArg()
		option "bar", "Some bar" withOptionalArg()
	}
	run { options -> println "Hello ${options.nonOptionArguments()}: ${options.has('foo')} ${options.valueOf('bar')}" }
}
