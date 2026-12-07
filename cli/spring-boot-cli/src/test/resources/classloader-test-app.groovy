/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

import org.springframework.util.*

@Component
public class Test implements CommandLineRunner {

	public void run(String... args) throws Exception {
		println "HasClasses-" + ClassUtils.isPresent("missing", null) + "-" +
			ClassUtils.isPresent("org.springframework.boot.SpringApplication", null) + "-" +
			ClassUtils.isPresent(args[0], null)
	}

}

