/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import java.util.List;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.LazyInitializationBeanFactoryPostProcessor;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.web.server.context.ConfigurableWebServerApplicationContext;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.AnnotationConfigRegistry;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.util.Assert;

/**
 * {@link SmartLifecycle} used to initialize the management context when it's running on a
 * different port.
 *
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Manthan Sharma
 */
class ChildManagementContextInitializer implements SmartLifecycle {

	private final ManagementContextFactory managementContextFactory;

	private final AbstractApplicationContext parentContext;

	private volatile @Nullable ConfigurableApplicationContext managementContext;

	ChildManagementContextInitializer(ManagementContextFactory managementContextFactory,
			AbstractApplicationContext parentContext) {
		this.managementContextFactory = managementContextFactory;
		this.parentContext = parentContext;
	}

	@Override
	public void start() {
		if (!(this.parentContext instanceof WebServerApplicationContext)) {
			return;
		}
		ConfigurableApplicationContext managementContext = this.managementContext;
		if (managementContext == null) {
			managementContext = createManagementContext(this.managementContextFactory, this.parentContext);
			registerBeans(this.managementContextFactory, this.parentContext, managementContext);
			managementContext.refresh();
			this.managementContext = managementContext;
		}
		else {
			managementContext.start();
		}
	}

	@Override
	public void stop() {
		ConfigurableApplicationContext managementContext = this.managementContext;
		if (managementContext != null) {
			if (this.parentContext.isClosed()) {
				managementContext.close();
			}
			else {
				managementContext.stop();
			}
		}
	}

	@Override
	public boolean isRunning() {
		ConfigurableApplicationContext managementContext = this.managementContext;
		return managementContext != null && managementContext.isRunning();
	}

	@Override
	public int getPhase() {
		return WebServerApplicationContext.GRACEFUL_SHUTDOWN_PHASE - 512;
	}

	@Nullable ConfigurableApplicationContext getManagementContext() {
		return this.managementContext;
	}

	static ConfigurableApplicationContext createManagementContext(ManagementContextFactory managementContextFactory,
			AbstractApplicationContext parentContext) {
		ConfigurableApplicationContext managementContext = managementContextFactory
			.createManagementContext(parentContext);
		managementContext.setId(parentContext.getId() + ":management");
		if (managementContext instanceof ConfigurableWebServerApplicationContext webServerApplicationContext) {
			webServerApplicationContext.setServerNamespace("management");
		}
		if (managementContext instanceof DefaultResourceLoader resourceLoader) {
			resourceLoader.setClassLoader(parentContext.getClassLoader());
		}
		CloseManagementContextListener.addIfPossible(parentContext, managementContext);
		return managementContext;
	}

	static void registerBeans(ManagementContextFactory managementContextFactory,
			AbstractApplicationContext parentContext, ConfigurableApplicationContext managementContext) {
		ApplicationContextInitializer<ConfigurableApplicationContext> initializer = managementContextFactory
			.getApplicationContextInitializer();
		if (initializer != null) {
			initializer.initialize(managementContext);
			return;
		}
		Assert.isInstanceOf(AnnotationConfigRegistry.class, managementContext);
		AnnotationConfigRegistry registry = (AnnotationConfigRegistry) managementContext;
		managementContextFactory.registerWebServerFactoryBeans(parentContext, managementContext, registry);
		registry.register(EnableChildManagementContextConfiguration.class, PropertyPlaceholderAutoConfiguration.class);
		if (isLazyInitialization(parentContext)) {
			managementContext.addBeanFactoryPostProcessor(new LazyInitializationBeanFactoryPostProcessor());
		}
	}

	private static boolean isLazyInitialization(AbstractApplicationContext parentContext) {
		List<BeanFactoryPostProcessor> postProcessors = parentContext.getBeanFactoryPostProcessors();
		return postProcessors.stream().anyMatch(LazyInitializationBeanFactoryPostProcessor.class::isInstance);
	}

	/**
	 * {@link ApplicationListener} to propagate the {@link ApplicationFailedEvent} from a
	 * parent to a child.
	 */
	private static class CloseManagementContextListener implements ApplicationListener<ApplicationEvent> {

		private final ApplicationContext parentContext;

		private final ConfigurableApplicationContext childContext;

		CloseManagementContextListener(ApplicationContext parentContext, ConfigurableApplicationContext childContext) {
			this.parentContext = parentContext;
			this.childContext = childContext;
		}

		@Override
		public void onApplicationEvent(ApplicationEvent event) {
			if (event instanceof ApplicationFailedEvent applicationFailedEvent) {
				onApplicationFailedEvent(applicationFailedEvent);
			}
		}

		private void onApplicationFailedEvent(ApplicationFailedEvent event) {
			propagateCloseIfNecessary(event.getApplicationContext());
		}

		private void propagateCloseIfNecessary(@Nullable ApplicationContext applicationContext) {
			if (applicationContext == this.parentContext) {
				this.childContext.close();
			}
		}

		static void addIfPossible(ApplicationContext parentContext, ConfigurableApplicationContext childContext) {
			if (parentContext instanceof ConfigurableApplicationContext configurableApplicationContext) {
				add(configurableApplicationContext, childContext);
			}
		}

		private static void add(ConfigurableApplicationContext parentContext,
				ConfigurableApplicationContext childContext) {
			parentContext.addApplicationListener(new CloseManagementContextListener(parentContext, childContext));
		}

	}

}
