/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.autoconfigure.metrics;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.data.metrics.MetricsRepositoryMethodInvocationListener;
import org.springframework.data.repository.core.support.RepositoryFactoryBeanSupport;
import org.springframework.data.repository.core.support.RepositoryFactoryCustomizer;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;
import org.springframework.util.Assert;
import org.springframework.util.function.SingletonSupplier;

/**
 * {@link BeanPostProcessor} to apply a {@link MetricsRepositoryMethodInvocationListener}
 * to all {@link RepositoryFactorySupport repository factories}.
 *
 * @author Phillip Webb
 */
class MetricsRepositoryMethodInvocationListenerBeanPostProcessor implements BeanPostProcessor {

	private final RepositoryFactoryCustomizer customizer;

	MetricsRepositoryMethodInvocationListenerBeanPostProcessor(
			SingletonSupplier<MetricsRepositoryMethodInvocationListener> listener) {
		this.customizer = new MetricsRepositoryFactoryCustomizer(listener);
	}

	@Override
	public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof RepositoryFactoryBeanSupport) {
			((RepositoryFactoryBeanSupport<?, ?, ?>) bean).addRepositoryFactoryCustomizer(this.customizer);
		}
		return bean;
	}

	private static final class MetricsRepositoryFactoryCustomizer implements RepositoryFactoryCustomizer {

		private final SingletonSupplier<MetricsRepositoryMethodInvocationListener> listenerSupplier;

		private MetricsRepositoryFactoryCustomizer(
				SingletonSupplier<MetricsRepositoryMethodInvocationListener> listenerSupplier) {
			this.listenerSupplier = listenerSupplier;
		}

		@Override
		public void customize(RepositoryFactorySupport repositoryFactory) {
			MetricsRepositoryMethodInvocationListener listener = this.listenerSupplier.get();
			Assert.state(listener != null, "'listener' must not be null");
			repositoryFactory.addInvocationListener(listener);
		}

	}

}
