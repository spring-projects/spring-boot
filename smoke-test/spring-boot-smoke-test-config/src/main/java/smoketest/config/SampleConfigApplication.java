/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(FromEnvConfigurationProperties.class)
public class SampleConfigApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleConfigApplication.class, args);
	}

}
