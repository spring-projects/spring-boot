/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.graphql;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

@Component
public class GreetingService {

	@PreAuthorize("hasRole('ADMIN')")
	public String greet(String name) {
		return "Hello, " + name + "!";
	}

}
