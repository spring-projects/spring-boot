/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.conditionalonclass;

import org.springframework.boot.build.architecture.annotations.TestConditionalOnClass;
import org.springframework.context.annotation.Bean;

class OnBeanMethod {

	@Bean
	@TestConditionalOnClass(String.class)
	String helloWorld() {
		return "Hello World";
	}

}
