/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.actuator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.springframework.boot.test.context.SpringBootContextLoader;

class ApplicationStartupSpringBootContextLoader extends SpringBootContextLoader {

	@Override
	protected SpringApplication getSpringApplication() {
		SpringApplication application = new SpringApplication();
		application.setApplicationStartup(new BufferingApplicationStartup(1024));
		return application;
	}

}
