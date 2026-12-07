/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.profile.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({ "generic" })
public class GenericService implements MessageService {

	@Value("${test.hello:Hello}")
	private String hello;

	@Value("${test.name:World}")
	private String name;

	@Override
	public String getMessage() {
		return this.hello + " " + this.name;
	}

}
