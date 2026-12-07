/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.actuator.extension;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(proxyBeanMethods = false)
public class SampleActuatorExtensionApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleActuatorExtensionApplication.class, args);
	}

}
