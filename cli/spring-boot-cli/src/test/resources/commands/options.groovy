/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

 def foo() {
	 "Foo"
 }

command("foo") {

	options {
		option "foo", "A foo of type String"
		option "bar", "Bar has a value" withOptionalArg() ofType Integer
	}

	run { options ->
		println "Hello ${foo()}: bar=${options.valueOf('bar')}"
	}

}
