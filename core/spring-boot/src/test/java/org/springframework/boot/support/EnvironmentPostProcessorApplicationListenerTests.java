/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.support;

import java.io.BufferedWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import org.apache.commons.logging.Log;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.aot.AotDetector;
import org.springframework.aot.generate.GenerationContext;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.TypeReference;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;
import org.springframework.aot.test.generate.TestGenerationContext;
import org.springframework.beans.factory.aot.BeanFactoryInitializationAotContribution;
import org.springframework.beans.factory.aot.BeanFactoryInitializationCode;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.bootstrap.BootstrapRegistry;
import org.springframework.boot.bootstrap.DefaultBootstrapContext;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.boot.context.logging.LoggingApplicationListener;
import org.springframework.boot.logging.DeferredLogFactory;
import org.springframework.boot.logging.DeferredLogs;
import org.springframework.boot.logging.LoggingInitializationContext;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.boot.support.EnvironmentPostProcessorApplicationListener.DeferredLogsSwitchOverListener;
import org.springframework.boot.support.EnvironmentPostProcessorApplicationListener.EnvironmentBeanFactoryInitializationAotProcessor;
import org.springframework.boot.testsupport.classpath.ClassPathExclusions;
import org.springframework.boot.testsupport.system.CapturedOutput;
import org.springframework.boot.testsupport.system.OutputCaptureExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.aot.ApplicationContextAotGenerator;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.core.test.tools.Compiled;
import org.springframework.core.test.tools.TestCompiler;
import org.springframework.javapoet.ClassName;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.env.MockPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.StringUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;

/**
 * Tests for {@link EnvironmentPostProcessorApplicationListener}.
 *
 * @author Phillip Webb
 * @author Stephane Nicoll
 */
class EnvironmentPostProcessorApplicationListenerTests {

	private ClassLoader createClassLoaderWithAdditionalSpringFactories(Path tempDir, Properties properties) {
		return new ClassLoader(getClass().getClassLoader()) {
			@Override
			public Enumeration<URL> getResources(String name) throws IOException {
				Enumeration<URL> resources = super.getResources(name);
				if (SpringFactoriesLoader.FACTORIES_RESOURCE_LOCATION.equals(name)) {
					Path springFactories = tempDir.resolve("spring.factories");
					try (BufferedWriter writer = Files.newBufferedWriter(springFactories)) {
						properties.store(writer, "");
					}
					List<URL> allResources = new ArrayList<>();
					allResources.add(springFactories.toUri().toURL());
					allResources.addAll(Collections.list(resources));
					return Collections.enumeration(allResources);
				}
				return resources;
			}
		};
	}

	@Nested
	class ListenerTests {

		private final DeferredLogs deferredLogs = spy(new DeferredLogs());

		private final DefaultBootstrapContext bootstrapContext = spy(new DefaultBootstrapContext());

		private final EnvironmentPostProcessorApplicationListener listener = new EnvironmentPostProcessorApplicationListener();

		@BeforeEach
		void setup() {
			ReflectionTestUtils.setField(this.listener, "deferredLogs", this.deferredLogs);
			ReflectionTestUtils.setField(this.listener, "postProcessorsFactory",
					(Function<ClassLoader, EnvironmentPostProcessorsFactory>) (
							classLoader) -> EnvironmentPostProcessorsFactory.of(TestEnvironmentPostProcessor.class));
		}

		@Test
		void createUsesSpringFactories() {
			EnvironmentPostProcessorApplicationListener listener = new EnvironmentPostProcessorApplicationListener();
			assertThat(listener.getEnvironmentPostProcessors(null, this.bootstrapContext)).hasSizeGreaterThan(1);
		}

		@Test
		void createWhenHasFactoryUsesFactory() {
			EnvironmentPostProcessorApplicationListener listener = EnvironmentPostProcessorApplicationListener
				.with(EnvironmentPostProcessorsFactory.of(TestEnvironmentPostProcessor.class));
			List<EnvironmentPostProcessor> postProcessors = listener.getEnvironmentPostProcessors(null,
					this.bootstrapContext);
			assertThat(postProcessors).hasSize(1);
			assertThat(postProcessors.get(0)).isInstanceOf(TestEnvironmentPostProcessor.class);
		}

		@Test
		void supportsEventTypeWhenApplicationEnvironmentPreparedEventReturnsTrue() {
			assertThat(this.listener.supportsEventType(ApplicationEnvironmentPreparedEvent.class)).isTrue();
		}

		@Test
		void supportsEventTypeWhenApplicationPreparedEventReturnsTrue() {
			assertThat(this.listener.supportsEventType(ApplicationPreparedEvent.class)).isTrue();
		}

		@Test
		void supportsEventTypeWhenApplicationFailedEventReturnsTrue() {
			assertThat(this.listener.supportsEventType(ApplicationFailedEvent.class)).isTrue();
		}

		@Test
		void supportsEventTypeWhenOtherEventReturnsFalse() {
			assertThat(this.listener.supportsEventType(ApplicationStartingEvent.class)).isFalse();
		}

		@Test
		void onApplicationEventWhenApplicationEnvironmentPreparedEventCallsPostProcessors() {
			SpringApplication application = mock(SpringApplication.class);
			MockEnvironment environment = new MockEnvironment();
			ApplicationEnvironmentPreparedEvent event = new ApplicationEnvironmentPreparedEvent(this.bootstrapContext,
					application, new String[0], environment);
			this.listener.onApplicationEvent(event);
			assertThat(environment.getProperty("processed")).isEqualTo("true");
		}

		@Test
		void onApplicationEventWhenApplicationPreparedEventSwitchesLogs() {
			SpringApplication application = mock(SpringApplication.class);
			ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
			ApplicationPreparedEvent event = new ApplicationPreparedEvent(application, new String[0], context);
			this.listener.onApplicationEvent(event);
			then(this.deferredLogs).should().switchOverAll();
		}

		@Test
		void onApplicationEventWhenApplicationFailedEventSwitchesLogs() {
			SpringApplication application = mock(SpringApplication.class);
			ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
			ApplicationFailedEvent event = new ApplicationFailedEvent(application, new String[0], context,
					new RuntimeException());
			this.listener.onApplicationEvent(event);
			then(this.deferredLogs).should().switchOverAll();
		}

		@Test
		void deferredLogsSwitchOverListenerOrder() {
			assertThat(new DeferredLogsSwitchOverListener().getOrder())
				.isEqualTo(LoggingApplicationListener.DEFAULT_ORDER + 1);
		}

		@Test
		void onApplicationFailedEventWhenSwitchOverListenerIsRegisteredDefersSwitchingLogs() {
			SpringApplication application = mock(SpringApplication.class);
			DeferredLogsSwitchOverListener switchOverListener = new DeferredLogsSwitchOverListener();
			given(application.getListeners()).willReturn(Set.of(this.listener, switchOverListener));
			ApplicationFailedEvent event = new ApplicationFailedEvent(application, new String[0], null,
					new RuntimeException());
			this.listener.onApplicationEvent(event);
			then(this.deferredLogs).should(never()).switchOverAll();
			switchOverListener.onApplicationEvent(event);
			then(this.deferredLogs).should().switchOverAll();
		}

		@Test
		void onApplicationFailedEventWhenSwitchOverListenerIsNotRegisteredSwitchesLogs() {
			SpringApplication application = mock(SpringApplication.class);
			given(application.getListeners()).willReturn(Set.of(this.listener));
			ApplicationFailedEvent event = new ApplicationFailedEvent(application, new String[0], null,
					new RuntimeException());
			this.listener.onApplicationEvent(event);
			then(this.deferredLogs).should().switchOverAll();
		}

		@Test
		void onApplicationFailedEventWhenListenerIsNotRegisteredSwitchesLogs() {
			SpringApplication application = mock(SpringApplication.class);
			given(application.getListeners()).willReturn(Set.of(new DeferredLogsSwitchOverListener()));
			ApplicationFailedEvent event = new ApplicationFailedEvent(application, new String[0], null,
					new RuntimeException());
			this.listener.onApplicationEvent(event);
			then(this.deferredLogs).should().switchOverAll();
		}

		static class TestEnvironmentPostProcessor implements EnvironmentPostProcessor {

			TestEnvironmentPostProcessor(DeferredLogFactory logFactory, BootstrapRegistry bootstrapRegistry) {
				assertThat(logFactory).isNotNull();
				assertThat(bootstrapRegistry).isNotNull();
			}

			@Override
			public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
				((MockEnvironment) environment).setProperty("processed", "true");
			}

		}

	}

	@Nested
	@ExtendWith(OutputCaptureExtension.class)
	@ClassPathExclusions("log4j*.jar")
	class ApplicationFailureTests {

		private static final String DEFERRED_LOG_MESSAGE = "Deferred log from environment post-processor";

		@Test
		void environmentPostProcessorFailureReplaysDeferredLogs(@TempDir Path tempDir, CapturedOutput output) {
			SpringApplication application = createApplication(tempDir);
			assertThatIllegalStateException()
				.isThrownBy(() -> run(application, "--test.fail-environment-post-processor=true"))
				.withMessage("Environment post-processor failed");
			assertThat(output).contains(DEFERRED_LOG_MESSAGE);
		}

		@Test
		void initializerFailureReplaysDeferredLogs(@TempDir Path tempDir, CapturedOutput output) {
			SpringApplication application = createApplication(tempDir);
			application.addInitializers((context) -> {
				throw new IllegalStateException("Initializer failed");
			});
			assertThatIllegalStateException().isThrownBy(() -> run(application)).withMessage("Initializer failed");
			assertThat(output).contains(DEFERRED_LOG_MESSAGE);
		}

		@Test
		void runnerFailureDoesNotReplayDeferredLogsAgain(@TempDir Path tempDir, CapturedOutput output) {
			SpringApplication application = createApplication(tempDir);
			Exception failure = new Exception("Runner failed");
			ApplicationRunner runner = (args) -> {
				assertThat(output).containsOnlyOnce(DEFERRED_LOG_MESSAGE);
				throw failure;
			};
			application.addInitializers((context) -> context.getBeanFactory().registerSingleton("runner", runner));
			assertThatIllegalStateException().isThrownBy(() -> run(application)).withCause(failure);
			assertThat(output).containsOnlyOnce(DEFERRED_LOG_MESSAGE);
		}

		private SpringApplication createApplication(Path tempDir) {
			Properties properties = new Properties();
			properties.put(EnvironmentPostProcessor.class.getName(), LoggingEnvironmentPostProcessor.class.getName());
			ClassLoader classLoader = createClassLoaderWithAdditionalSpringFactories(tempDir, properties);
			SpringApplication application = new SpringApplication(new DefaultResourceLoader(classLoader),
					TestApplication.class);
			application.setWebApplicationType(WebApplicationType.NONE);
			application.setRegisterShutdownHook(false);
			application.setDefaultProperties(Map.of("logging.register-shutdown-hook", "false"));
			return application;
		}

		private void run(SpringApplication application, String... args) {
			Properties systemProperties = (Properties) System.getProperties().clone();
			LoggingSystem loggingSystem = LoggingSystem.get(application.getClassLoader());
			try {
				// Start with uninitialized logging and a console appender
				loggingSystem.cleanUp();
				loggingSystem.initialize(new LoggingInitializationContext(new StandardEnvironment()), null, null);
				loggingSystem.cleanUp();
				application.run(args).close();
			}
			finally {
				loggingSystem.cleanUp();
				System.setProperties(systemProperties);
			}
		}

		static class LoggingEnvironmentPostProcessor implements EnvironmentPostProcessor {

			private final Log logger;

			LoggingEnvironmentPostProcessor(DeferredLogFactory logFactory) {
				this.logger = logFactory.getLog(getClass());
			}

			@Override
			public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
				this.logger.warn(DEFERRED_LOG_MESSAGE);
				if (environment.getProperty("test.fail-environment-post-processor", Boolean.class, false)) {
					throw new IllegalStateException("Environment post-processor failed");
				}
			}

		}

		@Configuration(proxyBeanMethods = false)
		static class TestApplication {

		}

	}

	@Nested
	class AotTests {

		private static final ClassName TEST_APP = ClassName.get("com.example", "TestApp");

		@Test
		void aotContributionIsNotNecessaryWithDefaultConfiguration() {
			assertThat(getContribution(new StandardEnvironment())).isNull();
		}

		@Test
		void aotContributionIsNotNecessaryWithDefaultProfileActive() {
			StandardEnvironment environment = new StandardEnvironment();
			environment.setDefaultProfiles("fallback");
			environment.setActiveProfiles("fallback");
			assertThat(getContribution(environment)).isNull();
		}

		@Test
		void aotContributionRegistersActiveProfiles() {
			ConfigurableEnvironment environment = new StandardEnvironment();
			environment.setActiveProfiles("one", "two");
			compile(createContext(environment), (compiled) -> {
				EnvironmentPostProcessor environmentPostProcessor = compiled.getInstance(EnvironmentPostProcessor.class,
						ClassName.get("com.example", "TestApp__EnvironmentPostProcessor").toString());
				StandardEnvironment freshEnvironment = new StandardEnvironment();
				environmentPostProcessor.postProcessEnvironment(freshEnvironment, new SpringApplication());
				assertThat(freshEnvironment.getActiveProfiles()).containsExactly("one", "two");
			});
		}

		@Test
		void aotContributionRegistersReflectionHints() {
			GenericApplicationContext applicationContext = new GenericApplicationContext();
			ConfigurableEnvironment environment = new StandardEnvironment();
			environment.setActiveProfiles("one", "two");
			applicationContext.getBeanFactory().registerSingleton("environment", environment);
			BeanFactoryInitializationAotContribution aotContribution = new EnvironmentBeanFactoryInitializationAotProcessor()
				.processAheadOfTime(applicationContext.getBeanFactory());
			assertThat(aotContribution).isNotNull();
			GenerationContext generationContext = new TestGenerationContext();
			aotContribution.applyTo(generationContext, mock(BeanFactoryInitializationCode.class));
			assertThat(RuntimeHintsPredicates.reflection()
				.onType(TypeReference.of(TestGenerationContext.TEST_TARGET + "__"
						+ EnvironmentPostProcessorApplicationListener.AOT_FEATURE_NAME))
				.withMemberCategory(MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS))
				.accepts(generationContext.getRuntimeHints());
		}

		@Test
		void shouldUseAotEnvironmentPostProcessor() {
			SpringApplication application = new SpringApplication(ExampleAotProcessedApp.class);
			application.setWebApplicationType(WebApplicationType.NONE);
			application.setMainApplicationClass(ExampleAotProcessedApp.class);
			System.setProperty(AotDetector.AOT_ENABLED, "true");
			try {
				ApplicationContext context = application.run();
				assertThat(context.getEnvironment().getActiveProfiles()).containsExactly("one", "three");
				assertThat(context.getBean("test")).isEqualTo("test");
			}
			finally {
				System.clearProperty(AotDetector.AOT_ENABLED);
			}
		}

		@Test
		void aotEnvironmentPostProcessorShouldBeAppliedFirst(@TempDir Path tempDir) {
			Properties properties = new Properties();
			properties.put(EnvironmentPostProcessor.class.getName(), TestEnvironmentPostProcessor.class.getName());
			ClassLoader classLoader = createClassLoaderWithAdditionalSpringFactories(tempDir, properties);
			DefaultResourceLoader resourceLoader = new DefaultResourceLoader(classLoader);

			SpringApplication application = new SpringApplication(ExampleAotProcessedApp.class);
			application.setResourceLoader(resourceLoader);
			application.setWebApplicationType(WebApplicationType.NONE);
			application.setMainApplicationClass(ExampleAotProcessedApp.class);
			System.setProperty(AotDetector.AOT_ENABLED, "true");
			try {
				ApplicationContext context = application.run();
				// See TestEnvironmentPostProcessor
				assertThat(context.getEnvironment().getProperty("test.activeProfiles")).isEqualTo("one,three");
				assertThat(context.getEnvironment().getActiveProfiles()).containsExactly("one", "three");
				assertThat(context.getBean("test")).isEqualTo("test");
			}
			finally {
				System.clearProperty(AotDetector.AOT_ENABLED);
			}
		}

		@Test
		void shouldBeLenientIfAotEnvironmentPostProcessorDoesNotExist() {
			SpringApplication application = new SpringApplication(ExampleAotProcessedNoProfileApp.class);
			application.setWebApplicationType(WebApplicationType.NONE);
			application.setMainApplicationClass(ExampleAotProcessedNoProfileApp.class);
			System.setProperty(AotDetector.AOT_ENABLED, "true");
			try {
				ApplicationContext context = application.run();
				assertThat(context.getEnvironment().getActiveProfiles()).isEmpty();
				assertThat(context.getBean("test")).isEqualTo("test");
			}
			finally {
				System.clearProperty(AotDetector.AOT_ENABLED);
			}
		}

		private @Nullable BeanFactoryInitializationAotContribution getContribution(
				ConfigurableEnvironment environment) {
			DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
			beanFactory.registerSingleton(ConfigurableApplicationContext.ENVIRONMENT_BEAN_NAME, environment);
			return new EnvironmentBeanFactoryInitializationAotProcessor().processAheadOfTime(beanFactory);
		}

		private GenericApplicationContext createContext(ConfigurableEnvironment environment) {
			GenericApplicationContext context = new GenericApplicationContext();
			context.setEnvironment(environment);
			return context;
		}

		private void compile(GenericApplicationContext context, Consumer<Compiled> compiled) {
			TestGenerationContext generationContext = new TestGenerationContext(TEST_APP);
			new ApplicationContextAotGenerator().processAheadOfTime(context, generationContext);
			generationContext.writeGeneratedContent();
			TestCompiler.forSystem()
				.withCompilerOptions("-Xlint:deprecation,removal", "-Werror")
				.with(generationContext)
				.compile(compiled);
		}

		static class TestEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

			@Override
			public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
				MockPropertySource propertySource = new MockPropertySource().withProperty("test.activeProfiles",
						StringUtils.arrayToCommaDelimitedString(environment.getActiveProfiles()));
				environment.getPropertySources().addLast(propertySource);
			}

			@Override
			public int getOrder() {
				return Ordered.HIGHEST_PRECEDENCE;
			}

		}

		static class ExampleAotProcessedApp {

		}

		static class ExampleAotProcessedApp__ApplicationContextInitializer
				implements ApplicationContextInitializer<ConfigurableApplicationContext> {

			@Override
			public void initialize(ConfigurableApplicationContext applicationContext) {
				applicationContext.getBeanFactory().registerSingleton("test", "test");
			}

		}

		static class ExampleAotProcessedApp__EnvironmentPostProcessor implements EnvironmentPostProcessor {

			@Override
			public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
				environment.addActiveProfile("one");
				environment.addActiveProfile("three");
			}

		}

		static class ExampleAotProcessedNoProfileApp {

		}

		static class ExampleAotProcessedNoProfileApp__ApplicationContextInitializer
				implements ApplicationContextInitializer<ConfigurableApplicationContext> {

			@Override
			public void initialize(ConfigurableApplicationContext applicationContext) {
				applicationContext.getBeanFactory().registerSingleton("test", "test");
			}

		}

	}

}
