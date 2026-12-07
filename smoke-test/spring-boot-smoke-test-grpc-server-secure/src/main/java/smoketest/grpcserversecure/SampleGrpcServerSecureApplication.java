/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.grpcserversecure;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleGrpcServerSecureApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleGrpcServerSecureApplication.class, args);
	}

}
