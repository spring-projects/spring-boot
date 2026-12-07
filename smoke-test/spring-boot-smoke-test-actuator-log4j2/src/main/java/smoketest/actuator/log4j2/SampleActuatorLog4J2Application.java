/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.actuator.log4j2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleActuatorLog4J2Application {

	public static void main(String[] args) {
		SpringApplication.run(SampleActuatorLog4J2Application.class, args);
	}

}
