/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.amqp;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SampleAmqpApplication {

	@Bean
	public ApplicationRunner runner(Sender sender) {
		return (args) -> sender.send("Hello");
	}

	public static void main(String[] args) {
		SpringApplication.run(SampleAmqpApplication.class, args);
	}

}
