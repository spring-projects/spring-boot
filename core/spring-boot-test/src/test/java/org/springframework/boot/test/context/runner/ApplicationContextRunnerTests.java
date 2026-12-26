/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context.runner;

import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.assertj.AssertableApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ApplicationContextRunner}.
 *
 * @author Stephane Nicoll
 * @author Phillip Webb
 * @author alvin61401-byte (GitHub)
 */
class ApplicationContextRunnerTests extends
		AbstractApplicationContextRunnerTests<ApplicationContextRunner, ConfigurableApplicationContext, AssertableApplicationContext> {

	@Override
	protected ApplicationContextRunner get() {
		return new ApplicationContextRunner();
	}

	@Override
	protected ApplicationContextRunner getWithAdditionalContextInterface() {
		return new ApplicationContextRunner(TestAnnotationConfigApplicationContext::new,
				AdditionalContextInterface.class);
	}

	@Test
	void runWithSystemEnvironmentShouldCopyExistingPropertySource() {
		Map<String, Object> source = Map.of("TEST_FOO", "original", "TEST_BAR", "retained");
		new ApplicationContextRunner(() -> {
			AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
			context.getEnvironment()
				.getPropertySources()
				.replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
						new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
								source));
			return context;
		}).withSystemEnvironment("TEST_FOO=updated").run((context) -> {
			assertThat(context.getEnvironment().getProperty("test.foo")).isEqualTo("updated");
			assertThat(context.getEnvironment().getProperty("test.bar")).isEqualTo("retained");
		});
		assertThat(source).containsEntry("TEST_FOO", "original");
	}

	@Test
	void runWithSystemEnvironmentWhenPropertySourceIsMissingShouldAddIt() {
		new ApplicationContextRunner(() -> {
			AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
			context.getEnvironment()
				.getPropertySources()
				.remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
			return context;
		}).withSystemEnvironment("TEST_FOO=bar")
			.run((context) -> assertThat(context.getEnvironment().getProperty("test.foo")).isEqualTo("bar"));
	}

	static class TestAnnotationConfigApplicationContext extends AnnotationConfigApplicationContext
			implements AdditionalContextInterface {

	}

}
