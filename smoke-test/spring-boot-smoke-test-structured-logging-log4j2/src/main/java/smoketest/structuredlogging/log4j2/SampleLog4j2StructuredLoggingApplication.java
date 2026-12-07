/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.structuredlogging.log4j2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleLog4j2StructuredLoggingApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleLog4j2StructuredLoggingApplication.class, args);
	}

}
