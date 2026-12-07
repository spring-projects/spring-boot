/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.grpcserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleGrpcServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleGrpcServerApplication.class, args);
	}

}
