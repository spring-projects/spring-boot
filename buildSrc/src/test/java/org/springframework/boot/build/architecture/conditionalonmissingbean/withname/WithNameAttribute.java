/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.conditionalonmissingbean.withname;

import org.springframework.boot.build.architecture.annotations.TestConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

class WithNameAttribute {

	@Bean
	@TestConditionalOnMissingBean(name = "myBean")
	String helloWorld() {
		return "Hello World";
	}

}
