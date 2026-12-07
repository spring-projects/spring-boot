/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.properties.scan.combined.d;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Madhura Bhave
 */
public class OtherCombinedConfiguration {

	@RestController
	@ConfigurationProperties("c")
	static class MyControllerProperties {

	}

}
