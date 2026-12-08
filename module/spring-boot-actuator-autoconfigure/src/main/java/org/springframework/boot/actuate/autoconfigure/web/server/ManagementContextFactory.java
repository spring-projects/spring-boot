/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import java.lang.reflect.Modifier;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.FatalBeanException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.ApplicationContextFactory;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.support.SystemEnvironmentPropertySourceEnvironmentPostProcessor;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigRegistry;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.util.Assert;

/**
 * Factory for creating a separate management context when the management web server is
 * running on a different port to the main application.
 * <p>
 * <strong>For internal use only.</strong>
 *
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Manthan Sharma
 * @since 4.0.0
 */
public final class ManagementContextFactory {

	private final WebApplicationType webApplicationType;

	private final @Nullable Class<? extends WebServerFactory> webServerFactoryClass;

	private final Class<?> @Nullable [] autoConfigurationClasses;

	private final @Nullable ApplicationContextInitializer<ConfigurableApplicationContext> applicationContextInitializer;

	public ManagementContextFactory(WebApplicationType webApplicationType,
			Class<? extends WebServerFactory> webServerFactoryClass, Class<?>... autoConfigurationClasses) {
		this.webApplicationType = webApplicationType;
		this.webServerFactoryClass = webServerFactoryClass;
		this.autoConfigurationClasses = autoConfigurationClasses;
		this.applicationContextInitializer = null;
	}

	@SuppressWarnings("unchecked")
	private ManagementContextFactory(WebApplicationType webApplicationType,
			ApplicationContextInitializer<? extends ConfigurableApplicationContext> applicationContextInitializer) {
		this.webApplicationType = webApplicationType;
		this.webServerFactoryClass = null;
		this.autoConfigurationClasses = null;
		this.applicationContextInitializer = (ApplicationContextInitializer<ConfigurableApplicationContext>) applicationContextInitializer;
	}

	/**
	 * Create a new {@link ManagementContextFactory} for AOT-processed management contexts
	 * initialized using the given {@link ApplicationContextInitializer}.
	 * @param webApplicationType the web application type
	 * @param applicationContextInitializer the initializer used to populate the
	 * management context
	 * @return a new {@link ManagementContextFactory} instance
	 * @since 4.2.1
	 */
	public static ManagementContextFactory forAot(WebApplicationType webApplicationType,
			ApplicationContextInitializer<? extends ConfigurableApplicationContext> applicationContextInitializer) {
		Assert.notNull(webApplicationType, "'webApplicationType' must not be null");
		Assert.notNull(applicationContextInitializer, "'applicationContextInitializer' must not be null");
		return new ManagementContextFactory(webApplicationType, applicationContextInitializer);
	}

	WebApplicationType getWebApplicationType() {
		return this.webApplicationType;
	}

	@Nullable ApplicationContextInitializer<ConfigurableApplicationContext> getApplicationContextInitializer() {
		return this.applicationContextInitializer;
	}

	public ConfigurableApplicationContext createManagementContext(ApplicationContext parentContext) {
		Environment parentEnvironment = parentContext.getEnvironment();
		ConfigurableEnvironment childEnvironment = ApplicationContextFactory.DEFAULT
			.createEnvironment(this.webApplicationType);
		Assert.state(childEnvironment != null, "'childEnvironment' must not be null");
		if (parentEnvironment instanceof ConfigurableEnvironment configurableParentEnvironment) {
			postProcessChildEnvironment(childEnvironment, configurableParentEnvironment);
		}
		ConfigurableApplicationContext managementContext = ApplicationContextFactory.DEFAULT
			.create(this.webApplicationType);
		Assert.state(managementContext != null, "'managementContext' must not be null");
		managementContext.setEnvironment(childEnvironment);
		managementContext.setParent(parentContext);
		return managementContext;
	}

	private void postProcessChildEnvironment(ConfigurableEnvironment childEnvironment,
			ConfigurableEnvironment parentEnvironment) {
		childEnvironment.setConversionService((parentEnvironment).getConversionService());
		SystemEnvironmentPropertySourceEnvironmentPostProcessor.postProcessEnvironment(childEnvironment,
				parentEnvironment);
	}

	public void registerWebServerFactoryBeans(ApplicationContext parentContext,
			ConfigurableApplicationContext managementContext, AnnotationConfigRegistry registry) {
		if (this.applicationContextInitializer != null) {
			this.applicationContextInitializer.initialize(managementContext);
			return;
		}
		if (this.autoConfigurationClasses != null && this.autoConfigurationClasses.length > 0) {
			registry.register(this.autoConfigurationClasses);
		}
		registerWebServerFactoryFromParent(parentContext, managementContext);
	}

	private void registerWebServerFactoryFromParent(ApplicationContext parentContext,
			ConfigurableApplicationContext managementContext) {
		try {
			if (this.webServerFactoryClass != null
					&& managementContext.getBeanFactory() instanceof BeanDefinitionRegistry registry) {
				registry.registerBeanDefinition("ManagementContextWebServerFactory", new RootBeanDefinition(
						determineWebServerFactoryClass(parentContext, this.webServerFactoryClass)));
			}
		}
		catch (NoSuchBeanDefinitionException ex) {
			// Ignore and assume auto-configuration
		}
	}

	private Class<?> determineWebServerFactoryClass(ApplicationContext parent,
			Class<? extends WebServerFactory> webServerFactoryClass) throws NoSuchBeanDefinitionException {
		Class<?> factoryClass = parent.getBean(webServerFactoryClass).getClass();
		if (cannotBeInstantiated(factoryClass)) {
			throw new FatalBeanException("ManagementContextWebServerFactory implementation " + factoryClass.getName()
					+ " cannot be instantiated. To allow a separate management port to be used, a top-level class "
					+ "or static inner class should be used instead");
		}
		return factoryClass;
	}

	private boolean cannotBeInstantiated(Class<?> factoryClass) {
		return factoryClass.isLocalClass()
				|| (factoryClass.isMemberClass() && !Modifier.isStatic(factoryClass.getModifiers()))
				|| factoryClass.isAnonymousClass();
	}

}
