/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.aot.AotServices;
import org.springframework.beans.factory.aot.BeanRegistrationAotProcessor;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.support.RegisteredBean;
import org.springframework.beans.factory.support.RootBeanDefinition;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ManagementContextBeanRegistrationAotProcessor}.
 *
 * @author Manthan Sharma
 */
class ManagementContextBeanRegistrationAotProcessorTests {

	private final ManagementContextBeanRegistrationAotProcessor processor = new ManagementContextBeanRegistrationAotProcessor();

	@Test
	void managementContextBeanRegistrationAotProcessorIsRegistered() {
		assertThat(AotServices.factories().load(BeanRegistrationAotProcessor.class))
			.anyMatch(ManagementContextBeanRegistrationAotProcessor.class::isInstance);
	}

	@Test
	void processAheadOfTimeWhenOtherBeanReturnsNull() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		beanFactory.registerBeanDefinition("other", new RootBeanDefinition(String.class));
		RegisteredBean registeredBean = RegisteredBean.of(beanFactory, "other");
		assertThat(this.processor.processAheadOfTime(registeredBean)).isNull();
	}

	@Test
	void processAheadOfTimeWithoutApplicationContextReturnsNull() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		beanFactory.registerBeanDefinition("managementContextFactory",
				new RootBeanDefinition(ManagementContextFactory.class));
		RegisteredBean registeredBean = RegisteredBean.of(beanFactory, "managementContextFactory");
		assertThat(this.processor.processAheadOfTime(registeredBean)).isNull();
	}

}
