/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.oauth2.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SampleOAuth2AuthorizationServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SampleOAuth2AuthorizationServerApplication.class);
	}

}
