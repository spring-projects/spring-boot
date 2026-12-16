/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.validation.autoconfigure;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.assertj.AssertableApplicationContext;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.ContextConsumer;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfigurationTests.CustomValidatorConfiguration.TestBeanPostProcessor;
import org.springframework.boot.validation.beanvalidation.MethodValidationExcludeFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.validation.beanvalidation.CustomValidatorBean;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.validation.beanvalidation.OptionalValidatorFactoryBean;
import org.springframework.validation.method.MethodValidationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ValidationAutoConfiguration}.
 *
 * @author Stephane Nicoll
 * @author Phillip Webb
 * @author Yanming Zhou
 * @author Taha Berk Amca
 */
class ValidationAutoConfigurationTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class));

	@Test
	void validationAutoConfigurationShouldConfigureDefaultValidator() {
		this.contextRunner.run((context) -> {
			assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("defaultValidator");
			assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
				.containsExactly("defaultValidator");
			assertThat(context.getBean(Validator.class)).isInstanceOf(LocalValidatorFactoryBean.class)
				.isEqualTo(context.getBean(org.springframework.validation.Validator.class));
			assertThat(isPrimaryBean(context, "defaultValidator")).isTrue();
		});
	}

	@Test
	void validationAutoConfigurationWhenUserProvidesValidatorShouldBackOff() {
		this.contextRunner.withUserConfiguration(UserDefinedValidatorConfig.class).run((context) -> {
			assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("customValidator");
			assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
				.containsExactly("customValidator");
			assertThat(context.getBean(Validator.class)).isInstanceOf(OptionalValidatorFactoryBean.class)
				.isEqualTo(context.getBean(org.springframework.validation.Validator.class));
			assertThat(isPrimaryBean(context, "customValidator")).isFalse();
		});
	}

	@Test
	void validationAutoConfigurationWhenUserProvidesDefaultValidatorShouldNotEnablePrimary() {
		this.contextRunner.withUserConfiguration(UserDefinedDefaultValidatorConfig.class).run((context) -> {
			assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("defaultValidator");
			assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
				.containsExactly("defaultValidator");
			assertThat(isPrimaryBean(context, "defaultValidator")).isFalse();
		});
	}

	@Test
	void validationAutoConfigurationWhenUserProvidesJsrValidatorShouldBackOff() {
		this.contextRunner.withUserConfiguration(UserDefinedJsrValidatorConfig.class).run((context) -> {
			assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("customValidator");
			assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class)).isEmpty();
			assertThat(isPrimaryBean(context, "customValidator")).isFalse();
		});
	}

	@Test
	void validationAutoConfigurationWhenUserProvidesSpringValidatorShouldCreateJsrValidator() {
		this.contextRunner.withUserConfiguration(UserDefinedSpringValidatorConfig.class).run((context) -> {
			assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("defaultValidator");
			assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
				.containsExactly("customValidator", "anotherCustomValidator", "defaultValidator");
			assertThat(context.getBean(Validator.class)).isInstanceOf(LocalValidatorFactoryBean.class)
				.isEqualTo(context.getBean(org.springframework.validation.Validator.class));
			assertThat(isPrimaryBean(context, "defaultValidator")).isTrue();
		});
	}

	@Test
	void validationAutoConfigurationWhenUserProvidesPrimarySpringValidatorShouldRemovePrimaryFlag() {
		this.contextRunner.withUserConfiguration(UserDefinedPrimarySpringValidatorConfig.class).run((context) -> {
			assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("defaultValidator");
			assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
				.containsExactly("customValidator", "anotherCustomValidator", "defaultValidator");
			assertThat(context.getBean(Validator.class)).isInstanceOf(LocalValidatorFactoryBean.class);
			assertThat(context.getBean(org.springframework.validation.Validator.class))
				.isEqualTo(context.getBean("anotherCustomValidator"));
			assertThat(isPrimaryBean(context, "defaultValidator")).isFalse();
		});
	}

	@Test
	void whenUserProvidesSpringValidatorInParentContextThenAutoConfiguredValidatorIsPrimary() {
		new ApplicationContextRunner().withUserConfiguration(UserDefinedSpringValidatorConfig.class).run((parent) -> {
			this.contextRunner.withParent(parent).run((context) -> {
				assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("defaultValidator");
				assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
					.containsExactly("defaultValidator");
				assertThat(BeanFactoryUtils.beanNamesForTypeIncludingAncestors(context.getBeanFactory(),
						org.springframework.validation.Validator.class))
					.containsExactly("defaultValidator", "customValidator", "anotherCustomValidator");
				assertThat(isPrimaryBean(context, "defaultValidator")).isTrue();
			});
		});
	}

	@Test
	void whenUserProvidesPrimarySpringValidatorInParentContextThenAutoConfiguredValidatorIsPrimary() {
		new ApplicationContextRunner().withUserConfiguration(UserDefinedPrimarySpringValidatorConfig.class)
			.run((parent) -> {
				this.contextRunner.withParent(parent).run((context) -> {
					assertThat(context.getBeanNamesForType(Validator.class)).containsExactly("defaultValidator");
					assertThat(context.getBeanNamesForType(org.springframework.validation.Validator.class))
						.containsExactly("defaultValidator");
					assertThat(BeanFactoryUtils.beanNamesForTypeIncludingAncestors(context.getBeanFactory(),
							org.springframework.validation.Validator.class))
						.containsExactly("defaultValidator", "customValidator", "anotherCustomValidator");
					assertThat(isPrimaryBean(context, "defaultValidator")).isTrue();
				});
			});
	}

	@Test
	void validationIsEnabled() {
		this.contextRunner.withUserConfiguration(SampleService.class).run((context) -> {
			assertThat(context.getBeansOfType(Validator.class)).hasSize(1);
			SampleService service = context.getBean(SampleService.class);
			service.doSomething("Valid");
			assertThatExceptionOfType(ConstraintViolationException.class).isThrownBy(() -> service.doSomething("KO"));
		});
	}

	@Test
	void classCanBeExcludedFromValidation() {
		this.contextRunner.withUserConfiguration(ExcludedServiceConfiguration.class).run((context) -> {
			assertThat(context.getBeansOfType(Validator.class)).hasSize(1);
			ExcludedService service = context.getBean(ExcludedService.class);
			service.doSomething("Valid");
			assertThatNoException().isThrownBy(() -> service.doSomething("KO"));
		});
	}

	@Test
	void validationUsesCglibProxy() {
		this.contextRunner.withUserConfiguration(DefaultAnotherSampleService.class).run((context) -> {
			assertThat(context.getBeansOfType(Validator.class)).hasSize(1);
			DefaultAnotherSampleService service = context.getBean(DefaultAnotherSampleService.class);
			service.doSomething(42);
			assertThatExceptionOfType(ConstraintViolationException.class).isThrownBy(() -> service.doSomething(2));
		});
	}

	@Test
	void methodValidationReusesCglibProxyClassAcrossContexts() {
		assertCglibProxyClassReused(this.contextRunner.withUserConfiguration(SampleService.class), 0);
	}

	@Test
	void methodValidationReusesCglibProxyClassWithConfigurationProperties() {
		assertCglibProxyClassReused(this.contextRunner
			.withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class))
			.withUserConfiguration(SampleService.class), 1);
	}

	@Test
	void validationCanBeConfiguredToUseJdkProxy() {
		this.contextRunner.withUserConfiguration(AnotherSampleServiceConfiguration.class)
			.withPropertyValues("spring.aop.proxy-target-class=false")
			.run((context) -> {
				assertThat(context.getBeansOfType(Validator.class)).hasSize(1);
				assertThat(context.getBeansOfType(DefaultAnotherSampleService.class)).isEmpty();
				AnotherSampleService service = context.getBean(AnotherSampleService.class);
				service.doSomething(42);
				assertThatExceptionOfType(ConstraintViolationException.class).isThrownBy(() -> service.doSomething(2));
			});
	}

	@Test
	void validationCanBeConfiguredToAdaptConstraintViolations() {
		this.contextRunner.withUserConfiguration(AnotherSampleServiceConfiguration.class)
			.withPropertyValues("spring.validation.method.adapt-constraint-violations=true")
			.run((context) -> {
				assertThat(context.getBeansOfType(Validator.class)).hasSize(1);
				AnotherSampleService service = context.getBean(AnotherSampleService.class);
				service.doSomething(42);
				assertThatExceptionOfType(MethodValidationException.class).isThrownBy(() -> service.doSomething(2));
			});
	}

	@Test
	void validationUseDefaultAdaptToConstraintViolationsValue() {
		this.contextRunner.withUserConfiguration(AnotherSampleServiceConfiguration.class).run((context) -> {
			MethodValidationPostProcessor postProcessor = context.getBean(MethodValidationPostProcessor.class);
			assertThat(postProcessor).hasFieldOrPropertyWithValue("adaptConstraintViolations", false);
		});
	}

	@Test
	@SuppressWarnings("unchecked")
	void userDefinedMethodValidationPostProcessorTakesPrecedence() {
		this.contextRunner.withUserConfiguration(SampleConfiguration.class).run((context) -> {
			assertThat(context.getBeansOfType(Validator.class)).hasSize(1);
			Object userMethodValidationPostProcessor = context.getBean("testMethodValidationPostProcessor");
			assertThat(context.getBean(MethodValidationPostProcessor.class))
				.isSameAs(userMethodValidationPostProcessor);
			assertThat(context.getBeansOfType(MethodValidationPostProcessor.class)).hasSize(1);
			Object validator = ReflectionTestUtils.getField(userMethodValidationPostProcessor, "validator");
			assertThat(validator).isInstanceOf(Supplier.class);
			assertThat(context.getBean(Validator.class)).isNotSameAs(((Supplier<Validator>) validator).get());
		});
	}

	@Test
	void methodValidationPostProcessorValidatorDependencyDoesNotTriggerEarlyInitialization() {
		this.contextRunner.withUserConfiguration(CustomValidatorConfiguration.class)
			.run((context) -> assertThat(context.getBean(TestBeanPostProcessor.class).postProcessed)
				.contains("someService"));
	}

	@Test
	void validationIsEnabledInChildContext() {
		this.contextRunner.run((parent) -> new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
			.withUserConfiguration(SampleService.class)
			.withParent(parent)
			.run((context) -> {
				assertThat(context.getBeansOfType(Validator.class)).isEmpty();
				assertThat(parent.getBeansOfType(Validator.class)).hasSize(1);
				SampleService service = context.getBean(SampleService.class);
				service.doSomething("Valid");
				assertThatExceptionOfType(ConstraintViolationException.class)
					.isThrownBy(() -> service.doSomething("KO"));
			}));
	}

	@Test
	void configurationCustomizerBeansAreCalledInOrder() {
		this.contextRunner.withUserConfiguration(ConfigurationCustomizersConfiguration.class).run((context) -> {
			ValidationConfigurationCustomizer customizerOne = context.getBean("customizerOne",
					ValidationConfigurationCustomizer.class);
			ValidationConfigurationCustomizer customizerTwo = context.getBean("customizerTwo",
					ValidationConfigurationCustomizer.class);
			InOrder inOrder = Mockito.inOrder(customizerOne, customizerTwo);
			then(customizerTwo).should(inOrder).customize(any(jakarta.validation.Configuration.class));
			then(customizerOne).should(inOrder).customize(any(jakarta.validation.Configuration.class));
		});
	}

	private boolean isPrimaryBean(AssertableApplicationContext context, String beanName) {
		return ((BeanDefinitionRegistry) context.getSourceApplicationContext()).getBeanDefinition(beanName).isPrimary();
	}

	private void assertCglibProxyClassReused(ApplicationContextRunner runner, int expectedFilterCount) {
		List<Class<?>> proxyClasses = new ArrayList<>();
		ContextConsumer<AssertableApplicationContext> recordProxyClass = (context) -> {
			assertThat(context.getBeansOfType(MethodValidationExcludeFilter.class)).hasSize(expectedFilterCount);
			SampleService bean = context.getBean(SampleService.class);
			assertThat(bean).matches(AopUtils::isCglibProxy);
			proxyClasses.add(bean.getClass());
		};
		runner.run(recordProxyClass);
		runner.run(recordProxyClass);
		assertThat(proxyClasses).hasSize(2);
		assertThat(proxyClasses.get(1)).isSameAs(proxyClasses.get(0));
	}

	@Configuration(proxyBeanMethods = false)
	static class Config {

	}

	@Configuration(proxyBeanMethods = false)
	static class UserDefinedValidatorConfig {

		@Bean
		OptionalValidatorFactoryBean customValidator() {
			return new OptionalValidatorFactoryBean();
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class UserDefinedDefaultValidatorConfig {

		@Bean
		OptionalValidatorFactoryBean defaultValidator() {
			return new OptionalValidatorFactoryBean();
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class UserDefinedJsrValidatorConfig {

		@Bean
		Validator customValidator() {
			return mock(Validator.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class UserDefinedSpringValidatorConfig {

		@Bean
		org.springframework.validation.Validator customValidator() {
			return mock(org.springframework.validation.Validator.class);
		}

		@Bean
		org.springframework.validation.Validator anotherCustomValidator() {
			return mock(org.springframework.validation.Validator.class);
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class UserDefinedPrimarySpringValidatorConfig {

		@Bean
		org.springframework.validation.Validator customValidator() {
			return mock(org.springframework.validation.Validator.class);
		}

		@Bean
		@Primary
		org.springframework.validation.Validator anotherCustomValidator() {
			return mock(org.springframework.validation.Validator.class);
		}

	}

	@Validated
	static class SampleService {

		void doSomething(@Size(min = 3, max = 10) String name) {
		}

	}

	@Configuration(proxyBeanMethods = false)
	static final class ExcludedServiceConfiguration {

		@Bean
		ExcludedService excludedService() {
			return new ExcludedService();
		}

		@Bean
		MethodValidationExcludeFilter exclusionFilter() {
			return (type) -> type.equals(ExcludedService.class);
		}

	}

	@Validated
	static final class ExcludedService {

		void doSomething(@Size(min = 3, max = 10) String name) {
		}

	}

	interface AnotherSampleService {

		void doSomething(@Min(42) Integer counter);

	}

	@Validated
	static class DefaultAnotherSampleService implements AnotherSampleService {

		@Override
		public void doSomething(Integer counter) {
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class AnotherSampleServiceConfiguration {

		@Bean
		AnotherSampleService anotherSampleService() {
			return new DefaultAnotherSampleService();
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class SampleConfiguration {

		@Bean
		static MethodValidationPostProcessor testMethodValidationPostProcessor() {
			return new MethodValidationPostProcessor();
		}

	}

	@org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
	static class CustomValidatorConfiguration {

		CustomValidatorConfiguration(SomeService someService) {

		}

		@Bean
		Validator customValidator() {
			return new CustomValidatorBean();
		}

		@Bean
		static TestBeanPostProcessor testBeanPostProcessor() {
			return new TestBeanPostProcessor();
		}

		@Configuration(proxyBeanMethods = false)
		static class SomeServiceConfiguration {

			@Bean
			SomeService someService() {
				return new SomeService();
			}

		}

		static class SomeService {

		}

		static class TestBeanPostProcessor implements BeanPostProcessor {

			private final Set<String> postProcessed = new HashSet<>();

			@Override
			public Object postProcessAfterInitialization(Object bean, String name) {
				this.postProcessed.add(name);
				return bean;
			}

			@Override
			public Object postProcessBeforeInitialization(Object bean, String name) {
				return bean;
			}

		}

	}

	@Configuration(proxyBeanMethods = false)
	static class ConfigurationCustomizersConfiguration {

		@Bean
		@Order(1)
		ValidationConfigurationCustomizer customizerOne() {
			return mock(ValidationConfigurationCustomizer.class);
		}

		@Bean
		@Order(0)
		ValidationConfigurationCustomizer customizerTwo() {
			return mock(ValidationConfigurationCustomizer.class);
		}

	}

}
