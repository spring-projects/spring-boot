/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.devtools;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Controller;

@Controller
public class MyController {

	@PostConstruct
	public void slowRestart() throws InterruptedException {
		Thread.sleep(5000);
	}

}
