/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.autoconfigure;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestContextManager;
import org.springframework.test.context.cache.ContextCache;
import org.springframework.test.context.cache.DefaultCacheAwareContextLoaderDelegate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link OnFailureConditionReportContextCustomizerFactory}.
 *
 * @author Andy Wilkinson
 */
@ExtendWith(OutputCaptureExtension.class)
class OnFailureConditionReportContextCustomizerFactoryTests {

	@BeforeEach
	void clearCache() {
		ContextCache contextCache = (ContextCache) ReflectionTestUtils
			.getField(DefaultCacheAwareContextLoaderDelegate.class, "defaultContextCache");
		if (contextCache != null) {
			contextCache.reset();
		}
	}

	@Test
	void loadFailureShouldPrintReport(CapturedOutput output) {
		load();
		assertThat(output.getErr()).contains("TestAutoConfiguration matched");
		assertThat(output).contains("Error creating bean with name 'faultyBean'");
	}

	@Test
	@WithResource(name = "application.xml", content = "invalid xml")
	void loadFailureShouldNotPrintReportWhenApplicationPropertiesIsBroken(CapturedOutput output) {
		load();
		assertThat(output).doesNotContain("TestAutoConfiguration matched")
			.doesNotContain("Error creating bean with name 'faultyBean'")
			.contains("java.util.InvalidPropertiesFormatException");
	}

	@Test
	@WithResource(name = "application.properties", content = "spring.test.print-condition-evaluation-report=false")
	void loadFailureShouldNotPrintReportWhenDisabled(CapturedOutput output) {
		load();
		assertThat(output).doesNotContain("TestAutoConfiguration matched")
			.contains("Error creating bean with name 'faultyBean'");
	}

	private void load() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new TestContextManager(FailingTests.class).getTestContext().getApplicationContext());
	}

	@SpringBootTest
	static class FailingTests {

		@Configuration(proxyBeanMethods = false)
		@ImportAutoConfiguration(TestAutoConfiguration.class)
		static class TestConfig {

			@Bean
			String faultyBean() {
				throw new IllegalStateException();
			}

		}

	}

	@ConditionalOnProperty(value = "com.example.test.enabled", matchIfMissing = true)
	static class TestAutoConfiguration {

	}

}
