/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import javax.lang.model.element.Modifier;

import org.jspecify.annotations.Nullable;
import org.testcontainers.containers.Container;
import org.testcontainers.lifecycle.Startable;

import org.springframework.aot.generate.AccessControl;
import org.springframework.aot.generate.GeneratedMethod;
import org.springframework.aot.generate.GenerationContext;
import org.springframework.aot.hint.ExecutableMode;
import org.springframework.beans.factory.aot.BeanRegistrationAotContribution;
import org.springframework.beans.factory.aot.BeanRegistrationAotProcessor;
import org.springframework.beans.factory.aot.BeanRegistrationCode;
import org.springframework.beans.factory.aot.BeanRegistrationCodeFragments;
import org.springframework.beans.factory.aot.BeanRegistrationCodeFragmentsDecorator;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.InstanceSupplier;
import org.springframework.beans.factory.support.RegisteredBean;
import org.springframework.boot.testcontainers.context.DynamicPropertySourceMethodsImporter.DynamicPropertySourceMetadata;
import org.springframework.core.ResolvableType;
import org.springframework.javapoet.ClassName;
import org.springframework.javapoet.CodeBlock;
import org.springframework.javapoet.ParameterizedTypeName;
import org.springframework.javapoet.TypeName;
import org.springframework.javapoet.WildcardTypeName;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

/**
 * {@link BeanRegistrationAotProcessor} for
 * {@link ImportTestcontainers @ImportTestcontainers}.
 *
 * @author Wang Yi
 */
class ImportTestcontainersBeanRegistrationAotProcessor implements BeanRegistrationAotProcessor {

	@Override
	public @Nullable BeanRegistrationAotContribution processAheadOfTime(RegisteredBean registeredBean) {
		BeanDefinition beanDefinition = registeredBean.getMergedBeanDefinition();
		if (beanDefinition.getAttribute(TestcontainerFieldBeanDefinition.FIELD_ATTRIBUTE) instanceof Field field) {
			return BeanRegistrationAotContribution.withCustomCodeFragments(
					(codeFragments) -> new TestcontainerFieldBeanRegistrationCodeFragments(codeFragments,
							registeredBean, field));
		}
		if (beanDefinition.getAttribute(
				DynamicPropertySourceMethodsImporter.METADATA_ATTRIBUTE) instanceof DynamicPropertySourceMetadata metadata) {
			return BeanRegistrationAotContribution.withCustomCodeFragments(
					(codeFragments) -> new DynamicPropertySourceBeanRegistrationCodeFragments(codeFragments,
							registeredBean, metadata.definitionClass(), metadata.methods(),
							metadata.containerBeanNames()));
		}
		return null;
	}

	private static final class TestcontainerFieldBeanRegistrationCodeFragments
			extends BeanRegistrationCodeFragmentsDecorator {

		private final RegisteredBean registeredBean;

		private final Field field;

		private TestcontainerFieldBeanRegistrationCodeFragments(BeanRegistrationCodeFragments codeFragments,
				RegisteredBean registeredBean, Field field) {
			super(codeFragments);
			this.registeredBean = registeredBean;
			this.field = field;
		}

		@Override
		public ClassName getTarget(RegisteredBean registeredBean) {
			return ClassName.get(this.field.getDeclaringClass());
		}

		@Override
		public CodeBlock generateInstanceSupplierCode(GenerationContext generationContext,
				BeanRegistrationCode beanRegistrationCode, boolean allowDirectSupplierShortcut) {
			GeneratedMethod generatedMethod = beanRegistrationCode.getMethods().add("getInstance", (method) -> {
				TypeName returnType = getReturnType(beanRegistrationCode.getClassName());
				method.addJavadoc("Get the bean instance for '$L'.", this.registeredBean.getBeanName())
					.addModifiers(Modifier.PRIVATE, Modifier.STATIC)
					.returns(returnType);
				if (AccessControl.forMember(this.field).isAccessibleFrom(beanRegistrationCode.getClassName())) {
					Class<?> beanClass = this.registeredBean.getBeanClass();
					if (returnType instanceof ClassName && !beanClass.isAssignableFrom(this.field.getType())) {
						method.addStatement("return ($T) $T.$L", returnType, this.field.getDeclaringClass(),
								this.field.getName());
					}
					else {
						method.addStatement("return $T.$L", this.field.getDeclaringClass(), this.field.getName());
					}
				}
				else {
					generationContext.getRuntimeHints().reflection().registerField(this.field);
					if (AccessControl.forClass(this.field.getDeclaringClass())
						.isAccessibleFrom(beanRegistrationCode.getClassName())) {
						method.addStatement("$T field = $T.findField($T.class, $S)", Field.class, ReflectionUtils.class,
								this.field.getDeclaringClass(), this.field.getName());
					}
					else {
						method.addStatement("$T field = $T.findField($T.resolveClassName($S, null), $S)", Field.class,
								ReflectionUtils.class, ClassUtils.class, this.field.getDeclaringClass().getName(),
								this.field.getName());
					}
					method.addStatement("$T.state(field != null, $S)", Assert.class,
							"Container field '" + this.field.getName() + "' not found");
					method.addStatement("$T.makeAccessible(field)", ReflectionUtils.class);
					method.addStatement("return ($T) $T.getField(field, null)", returnType, ReflectionUtils.class);
				}
			});
			return CodeBlock.of("$T.using($T::$L)", InstanceSupplier.class, beanRegistrationCode.getClassName(),
					generatedMethod.getName());
		}

		private TypeName getReturnType(ClassName targetClassName) {
			Class<?> beanClass = this.registeredBean.getBeanClass();
			if (beanClass.getTypeParameters().length == 0
					&& AccessControl.forClass(beanClass).isAccessibleFrom(targetClassName)) {
				return ClassName.get(beanClass);
			}
			return ParameterizedTypeName.get(ClassName.get(Container.class), WildcardTypeName.subtypeOf(Object.class));
		}

	}

	private static final class DynamicPropertySourceBeanRegistrationCodeFragments
			extends BeanRegistrationCodeFragmentsDecorator {

		private static final String REGISTERED_BEAN_PARAMETER_NAME = "registeredBean";

		private final RegisteredBean registeredBean;

		private final Class<?> definitionClass;

		private final List<Method> methods;

		private final List<String> containerBeanNames;

		private DynamicPropertySourceBeanRegistrationCodeFragments(BeanRegistrationCodeFragments codeFragments,
				RegisteredBean registeredBean, Class<?> definitionClass, Set<Method> methods,
				List<String> containerBeanNames) {
			super(codeFragments);
			this.registeredBean = registeredBean;
			this.definitionClass = definitionClass;
			this.methods = methods.stream().sorted(Comparator.comparing(Method::getName)).toList();
			this.containerBeanNames = containerBeanNames;
		}

		@Override
		public ClassName getTarget(RegisteredBean registeredBean) {
			return ClassName.get(this.definitionClass);
		}

		@Override
		public CodeBlock generateNewBeanDefinitionCode(GenerationContext generationContext, ResolvableType beanType,
				BeanRegistrationCode beanRegistrationCode) {
			return super.generateNewBeanDefinitionCode(generationContext,
					ResolvableType.forClass(DynamicPropertyRegistrar.class), beanRegistrationCode);
		}

		@Override
		public CodeBlock generateInstanceSupplierCode(GenerationContext generationContext,
				BeanRegistrationCode beanRegistrationCode, boolean allowDirectSupplierShortcut) {
			GeneratedMethod generatedMethod = beanRegistrationCode.getMethods().add("getInstance", (method) -> {
				method.addJavadoc("Get the bean instance for '$L'.", this.registeredBean.getBeanName())
					.addModifiers(Modifier.PRIVATE, Modifier.STATIC)
					.returns(DynamicPropertyRegistrar.class)
					.addParameter(RegisteredBean.class, REGISTERED_BEAN_PARAMETER_NAME);
				CodeBlock.Builder code = CodeBlock.builder();
				code.beginControlFlow("return (registry) ->");
				code.beginControlFlow("$T containersBackedRegistry = (name, valueSupplier) ->",
						DynamicPropertyRegistry.class);
				code.beginControlFlow("registry.add(name, () ->");
				for (String containerBeanName : this.containerBeanNames) {
					code.addStatement("$L.getBeanFactory().getBean($S, $T.class).start()",
							REGISTERED_BEAN_PARAMETER_NAME, containerBeanName, Startable.class);
				}
				code.addStatement("return valueSupplier.get()");
				code.endControlFlow(")");
				code.unindent().add("};\n");
				int index = 0;
				for (Method targetMethod : this.methods) {
					if (AccessControl.forMember(targetMethod).isAccessibleFrom(beanRegistrationCode.getClassName())) {
						code.addStatement("$T.$L(containersBackedRegistry)", targetMethod.getDeclaringClass(),
								targetMethod.getName());
					}
					else {
						generationContext.getRuntimeHints()
							.reflection()
							.registerMethod(targetMethod, ExecutableMode.INVOKE);
						String methodVar = "method" + index++;
						if (AccessControl.forClass(targetMethod.getDeclaringClass())
							.isAccessibleFrom(beanRegistrationCode.getClassName())) {
							code.addStatement("$T $L = $T.findMethod($T.class, $S, $T.class)", Method.class, methodVar,
									ReflectionUtils.class, targetMethod.getDeclaringClass(), targetMethod.getName(),
									DynamicPropertyRegistry.class);
						}
						else {
							code.addStatement("$T $L = $T.findMethod($T.resolveClassName($S, null), $S, $T.class)",
									Method.class, methodVar, ReflectionUtils.class, ClassUtils.class,
									targetMethod.getDeclaringClass().getName(), targetMethod.getName(),
									DynamicPropertyRegistry.class);
						}
						code.addStatement("$T.state($L != null, $S)", Assert.class, methodVar,
								"@DynamicPropertySource method '" + targetMethod.getName() + "' not found");
						code.addStatement("$T.makeAccessible($L)", ReflectionUtils.class, methodVar);
						code.addStatement("$T.invokeMethod($L, null, containersBackedRegistry)", ReflectionUtils.class,
								methodVar);
					}
				}
				code.unindent().add("};\n");
				method.addCode(code.build());
			});
			return CodeBlock.of("$T.of($T::$L)", InstanceSupplier.class, beanRegistrationCode.getClassName(),
					generatedMethod.getName());
		}

	}

}
