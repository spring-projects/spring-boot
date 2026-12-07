/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.bfpp.nonstatic;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;

class NonStaticBeanFactoryPostProcessorConfiguration {

	@Bean
	BeanFactoryPostProcessor nonStaticBeanFactoryPostProcessor() {
		return (beanFactory) -> {
		};
	}

}
