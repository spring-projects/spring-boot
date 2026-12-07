/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.prometheus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SamplePrometheusApplication {

	public static void main(String[] args) {
		SpringApplication.run(SamplePrometheusApplication.class, args);
	}

}
