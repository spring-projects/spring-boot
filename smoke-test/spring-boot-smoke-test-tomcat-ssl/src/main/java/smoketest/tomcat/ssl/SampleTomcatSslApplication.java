/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.tomcat.ssl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleTomcatSslApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleTomcatSslApplication.class, args);
	}

}
