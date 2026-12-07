/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.bpp.nonstatic;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;

class NonStaticBeanPostProcessorConfiguration {

	@Bean
	BeanPostProcessor nonStaticBeanPostProcessor() {
		return new BeanPostProcessor() {

		};
	}

}
