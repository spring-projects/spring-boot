/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.context;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.beans.factory.aot.AotServices;
import org.springframework.beans.factory.aot.BeanRegistrationAotProcessor;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.aot.AbstractAotProcessor;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.test.tools.CompileWithForkedClassLoader;
import org.springframework.core.test.tools.TestCompiler;
import org.springframework.javapoet.ClassName;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ImportTestcontainersBeanRegistrationAotProcessor}.
 *
 * @author Wang Yi
 */
class ImportTestcontainersBeanRegistrationAotProcessorTests {

	@Test
	void importTestcontainersBeanRegistrationAotProcessorIsRegistered() {
		assertThat(AotServices.factories().load(BeanRegistrationAotProcessor.class))
			.anyMatch(ImportTestcontainersBeanRegistrationAotProcessor.class::isInstance);
	}

	@Test
	@CompileWithForkedClassLoader
	void aotContributedInitializerRegistersImportedContainerBean() {
		compile(ImportWithoutValue.class, (freshContext, generationContext) -> {
			freshContext.refresh();
			String[] beanNames = freshContext.getBeanNamesForType(TestContainer.class);
			assertThat(beanNames).hasSize(1);
			assertThat(freshContext.getBean(beanNames[0])).isSameAs(ImportWithoutValue.container);
		});
	}

	@Test
	@CompileWithForkedClassLoader
	void aotContributedInitializerRegistersPrivateContainerFieldBeanWithReflectionHint() {
		compile(ImportPrivateField.class, (freshContext, generationContext) -> {
			freshContext.refresh();
			String[] beanNames = freshContext.getBeanNamesForType(TestContainer.class);
			assertThat(beanNames).hasSize(1);
			assertThat(freshContext.getBean(beanNames[0])).isSameAs(ImportPrivateField.container);
			assertThat(RuntimeHintsPredicates.reflection().onFieldAccess(ImportPrivateField.class, "container"))
				.accepts(generationContext.getRuntimeHints());
		});
	}

	@Test
	@CompileWithForkedClassLoader
	void aotContributedInitializerRegistersContainerFromExternalInterface() {
		compile(ImportWithValue.class, (freshContext, generationContext) -> {
			freshContext.refresh();
			String[] beanNames = freshContext.getBeanNamesForType(TestContainer.class);
			assertThat(beanNames).hasSize(1);
			assertThat(freshContext.getBean(beanNames[0])).isSameAs(ContainerDefinitions.container);
		});
	}

	@Test
	@CompileWithForkedClassLoader
	void aotContributedInitializerRegistersContainerFromPrivateHolderClass() {
		compile(ImportPrivateHolder.class, (freshContext, generationContext) -> {
			freshContext.refresh();
			String[] beanNames = freshContext.getBeanNamesForType(TestContainer.class);
			assertThat(beanNames).hasSize(1);
			assertThat(freshContext.getBean(beanNames[0])).isSameAs(PrivateContainerDefinitions.container);
			assertThat(
					RuntimeHintsPredicates.reflection().onFieldAccess(PrivateContainerDefinitions.class, "container"))
				.accepts(generationContext.getRuntimeHints());
		});
	}

	@Test
	@CompileWithForkedClassLoader
	void aotContributedInitializerRegistersDynamicPropertySource() {
		ImportWithDynamicPropertySource.container.reset();
		compile(ImportWithDynamicPropertySource.class, (freshContext, generationContext) -> {
			freshContext.refresh();
			DynamicPropertyRegistrar registrar = freshContext.getBean(DynamicPropertyRegistrar.class);
			Map<String, Supplier<Object>> properties = new LinkedHashMap<>();
			registrar.accept(properties::put);
			assertThat(ImportWithDynamicPropertySource.container.isStarted()).isFalse();
			Supplier<Object> supplier = properties.get("container.port");
			assertThat(supplier).isNotNull();
			assertThat(supplier.get()).isEqualTo(12345);
			assertThat(ImportWithDynamicPropertySource.container.isStarted()).isTrue();
		});
	}

	@Test
	@CompileWithForkedClassLoader
	void aotContributedInitializerRegistersPrivateDynamicPropertySourceWithReflectionHint() {
		ImportWithPrivateDynamicPropertySource.container.reset();
		compile(ImportWithPrivateDynamicPropertySource.class, (freshContext, generationContext) -> {
			freshContext.refresh();
			DynamicPropertyRegistrar registrar = freshContext.getBean(DynamicPropertyRegistrar.class);
			Map<String, Supplier<Object>> properties = new LinkedHashMap<>();
			registrar.accept(properties::put);
			Supplier<Object> supplier = properties.get("container.private.port");
			assertThat(supplier).isNotNull();
			assertThat(supplier.get()).isEqualTo(54321);
			assertThat(ImportWithPrivateDynamicPropertySource.container.isStarted()).isTrue();
			assertThat(RuntimeHintsPredicates.reflection()
				.onMethodInvocation(ImportWithPrivateDynamicPropertySource.class, "containerProperties"))
				.accepts(generationContext.getRuntimeHints());
		});
	}

	@Test
	void aotProcessingDoesNotRequireDockerImageName() {
		String previous = System.setProperty(AbstractAotProcessor.AOT_PROCESSING, "true");
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.register(ImportFailingDockerImageName.class);
			TestGenerationContext generationContext = new TestGenerationContext(TestTarget.class);
			new ApplicationContextAotGenerator().processAheadOfTime(context, generationContext);
		}
		finally {
			if (previous != null) {
				System.setProperty(AbstractAotProcessor.AOT_PROCESSING, previous);
			}
			else {
				System.clearProperty(AbstractAotProcessor.AOT_PROCESSING);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private void compile(Class<?> configurationClass,
			BiConsumer<GenericApplicationContext, TestGenerationContext> freshContextConsumer) {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.register(configurationClass);
			TestGenerationContext generationContext = new TestGenerationContext(TestTarget.class);
			ClassName className = new ApplicationContextAotGenerator().processAheadOfTime(context, generationContext);
			generationContext.writeGeneratedContent();
			TestCompiler.forSystem()
				.withCompilerOptions("-Xlint:deprecation,removal", "-Werror")
				.with(generationContext)
				.compile((compiled) -> {
					GenericApplicationContext freshApplicationContext = new GenericApplicationContext();
					ApplicationContextInitializer<GenericApplicationContext> initializer = compiled
						.getInstance(ApplicationContextInitializer.class, className.toString());
					initializer.initialize(freshApplicationContext);
					freshContextConsumer.accept(freshApplicationContext, generationContext);
				});
		}
	}

	@ImportTestcontainers
	static class ImportWithoutValue {

		static TestContainer container = new TestContainer();

	}

	@ImportTestcontainers
	static class ImportPrivateField {

		private static final TestContainer container = new TestContainer();

	}

	@ImportTestcontainers(ContainerDefinitions.class)
	static class ImportWithValue {

	}

	interface ContainerDefinitions {

		TestContainer container = new TestContainer();

		default void marker() {
		}

	}

	@ImportTestcontainers(PrivateContainerDefinitions.class)
	static class ImportPrivateHolder {

	}

	private static final class PrivateContainerDefinitions {

		private static final TestContainer container = new TestContainer();

	}

	@ImportTestcontainers
	static class ImportWithDynamicPropertySource {

		static TestContainer container = new TestContainer();

		@DynamicPropertySource
		static void containerProperties(DynamicPropertyRegistry registry) {
			registry.add("container.port", () -> 12345);
		}

	}

	@ImportTestcontainers
	static class ImportWithPrivateDynamicPropertySource {

		private static final TestContainer container = new TestContainer();

		@DynamicPropertySource
		private static void containerProperties(DynamicPropertyRegistry registry) {
			registry.add("container.private.port", () -> 54321);
		}

	}

	@ImportTestcontainers
	static class ImportFailingDockerImageName {

		static FailingDockerImageNameContainer container = new FailingDockerImageNameContainer();

	}

	static class TestContainer extends GenericContainer<TestContainer> {

		private boolean started;

		TestContainer() {
			super("test:latest");
		}

		@Override
		public String getDockerImageName() {
			return "test:latest";
		}

		@Override
		public void start() {
			this.started = true;
		}

		boolean isStarted() {
			return this.started;
		}

		void reset() {
			this.started = false;
		}

	}

	static class FailingDockerImageNameContainer extends GenericContainer<FailingDockerImageNameContainer> {

		FailingDockerImageNameContainer() {
			super("test:latest");
		}

		@Override
		public String getDockerImageName() {
			throw new IllegalStateException("Docker environment not available");
		}

	}

	static class TestTarget {

	}

}
