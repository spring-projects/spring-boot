/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.simple.service;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class HelloWorldService {

	@Value("${test.name:World}")
	private String name;

	@Value("${test.duration:10s}")
	private Duration duration;

	public String getHelloMessage() {
		return "Hello " + this.name + " for " + this.duration.getSeconds() + " seconds";
	}

}
