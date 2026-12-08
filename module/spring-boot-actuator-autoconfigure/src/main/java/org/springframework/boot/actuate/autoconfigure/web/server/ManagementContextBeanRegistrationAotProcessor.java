/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import java.lang.reflect.Method;

import javax.lang.model.element.Modifier;

import org.jspecify.annotations.Nullable;

import org.springframework.aot.generate.GeneratedMethod;
import org.springframework.aot.generate.GenerationContext;
import org.springframework.beans.factory.aot.BeanRegistrationAotContribution;
import org.springframework.beans.factory.aot.BeanRegistrationAotProcessor;
import org.springframework.beans.factory.aot.BeanRegistrationCode;
import org.springframework.beans.factory.aot.BeanRegistrationCodeFragments;
import org.springframework.beans.factory.aot.BeanRegistrationCodeFragmentsDecorator;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.config.DependencyDescriptor;
import org.springframework.beans.factory.support.RegisteredBean;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.MethodParameter;
import org.springframework.javapoet.ClassName;
import org.springframework.javapoet.CodeBlock;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;

/**
 * {@link BeanRegistrationAotProcessor} that replaces a {@link ManagementContextFactory}
 * bean with an AOT-optimized variant backed by a pre-generated management context
 * initializer.
 *
 * @author Stephane Nicoll
 * @author Manthan Sharma
 */
class ManagementContextBeanRegistrationAotProcessor implements BeanRegistrationAotProcessor {

	@Override
	public @Nullable BeanRegistrationAotContribution processAheadOfTime(RegisteredBean registeredBean) {
		if (registeredBean.getBeanClass().equals(ManagementContextFactory.class)) {
			AbstractApplicationContext parentContext = getParentContext(registeredBean.getBeanFactory());
			if (parentContext != null) {
				return BeanRegistrationAotContribution.withCustomCodeFragments(
						(codeFragments) -> new AotContribution(codeFragments, registeredBean, parentContext));
			}
		}
		return null;
	}

	private @Nullable AbstractApplicationContext getParentContext(ConfigurableListableBeanFactory beanFactory) {
		Method method = ReflectionUtils.findMethod(ManagementContextBeanRegistrationAotProcessor.class,
				"resolveParentContext", ApplicationContext.class);
		Assert.state(method != null, "'method' must not be null");
		Object resolved = beanFactory.resolveDependency(new DependencyDescriptor(new MethodParameter(method, 0), false),
				null);
		return (resolved instanceof AbstractApplicationContext abstractApplicationContext) ? abstractApplicationContext
				: null;
	}

	@SuppressWarnings("unused")
	private static void resolveParentContext(ApplicationContext parentContext) {
	}

	private static class AotContribution extends BeanRegistrationCodeFragmentsDecorator {

		private final RegisteredBean registeredBean;

		private final AbstractApplicationContext parentContext;

		AotContribution(BeanRegistrationCodeFragments delegate, RegisteredBean registeredBean,
				AbstractApplicationContext parentContext) {
			super(delegate);
			this.registeredBean = registeredBean;
			this.parentContext = parentContext;
		}

		@Override
		public ClassName getTarget(RegisteredBean registeredBean) {
			return ClassName.get(ManagementContextFactory.class);
		}

		@Override
		public CodeBlock generateInstanceSupplierCode(GenerationContext generationContext,
				BeanRegistrationCode beanRegistrationCode, boolean allowDirectSupplierShortcut) {
			ManagementContextFactory managementContextFactory = this.registeredBean.getBeanFactory()
				.getBean(this.registeredBean.getBeanName(), ManagementContextFactory.class);
			ConfigurableApplicationContext managementContext = ChildManagementContextInitializer
				.createManagementContext(managementContextFactory, this.parentContext);
			ChildManagementContextInitializer.registerBeans(managementContextFactory, this.parentContext,
					managementContext);
			Assert.isInstanceOf(GenericApplicationContext.class, managementContext);
			GenerationContext managementGenerationContext = generationContext.withName("Management");
			ClassName generatedInitializerClassName = new ApplicationContextAotGenerator()
				.processAheadOfTime((GenericApplicationContext) managementContext, managementGenerationContext);
			GeneratedMethod generatedMethod = beanRegistrationCode.getMethods().add("getInstance", (method) -> {
				method.addJavadoc("Get the bean instance for '$L'.", this.registeredBean.getBeanName());
				method.addModifiers(Modifier.PRIVATE, Modifier.STATIC);
				method.returns(ManagementContextFactory.class);
				method.addStatement("return $T.forAot($T.$L, new $L())", ManagementContextFactory.class,
						WebApplicationType.class, managementContextFactory.getWebApplicationType().name(),
						generatedInitializerClassName);
			});
			return generatedMethod.toMethodReference().toCodeBlock();
		}

	}

}
