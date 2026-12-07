/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.integration;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SampleApplicationRunner implements ApplicationRunner {

	private final SampleMessageGateway gateway;

	public SampleApplicationRunner(SampleMessageGateway gateway) {
		this.gateway = gateway;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		for (String arg : args.getNonOptionArgs()) {
			this.gateway.echo(arg);
		}
	}

}
