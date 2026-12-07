/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.bfpp.parameters;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;

class ParametersBeanFactoryPostProcessorConfiguration {

	@Bean
	static BeanFactoryPostProcessor parametersBeanFactoryPostProcessor(Integer param) {
		return (beanFactory) -> {
		};
	}

	@Bean
	Integer beanOne() {
		return 1;
	}

	@Bean
	String beanTwo() {
		return "test";
	}

}
