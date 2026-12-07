/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test

// No security features added just a test that the dependencies are resolved
@Grab("spring-boot-starter-security")

@Controller
class Sample implements CommandLineRunner {

	@Override
	void run(String... args) {
		println "Hello World"
	}
}


