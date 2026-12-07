/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.graphql.autoconfigure;

import java.util.Collection;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.test.context.assertj.AssertableApplicationContext;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ConditionalOnGraphQlSchema}.
 *
 * @author Brian Clozel
 */
class DefaultGraphQlSchemaConditionTests {

	private final ApplicationContextRunner contextRunner = new ApplicationContextRunner();

	@Test
	@WithResource(name = "graphql/one.graphqls")
	@WithResource(name = "graphql/two.graphqls")
	void matchesWhenSchemaFilesAreDetected() {
		this.contextRunner.withUserConfiguration(TestingConfiguration.class).run((context) -> {
			didMatch(context);
			assertThat(conditionReportMessage(context)).contains("@ConditionalOnGraphQlSchema found schemas")
				.contains("@ConditionalOnGraphQlSchema did not find GraphQlSourceBuilderCustomizer");
		});
	}

	@Test
	void matchesWhenCustomizerIsDetected() {
		this.contextRunner.withUserConfiguration(CustomCustomizerConfiguration.class, TestingConfiguration.class)
			.withPropertyValues("spring.graphql.schema.locations=classpath:graphql/missing")
			.run((context) -> {
				didMatch(context);
				assertThat(conditionReportMessage(context)).contains(
						"@ConditionalOnGraphQlSchema did not find schema files in locations 'classpath:graphql/missing/'")
					.contains("@ConditionalOnGraphQlSchema found customizer myBuilderCustomizer");
			});
	}

	@Test
	void doesNotMatchWhenBothAreMissing() {
		this.contextRunner.withUserConfiguration(TestingConfiguration.class)
			.withPropertyValues("spring.graphql.schema.locations=classpath:graphql/missing")
			.run((context) -> {
				assertThat(context).doesNotHaveBean("success");
				assertThat(conditionReportMessage(context)).contains(
						"@ConditionalOnGraphQlSchema did not find schema files in locations 'classpath:graphql/missing/'")
					.contains("@ConditionalOnGraphQlSchema did not find GraphQlSourceBuilderCustomizer");
			});
	}

	private void didMatch(AssertableApplicationContext context) {
		assertThat(context).hasBean("success");
		assertThat(context.getBean("success")).isEqualTo("success");
	}

	private @Nullable String conditionReportMessage(AssertableApplicationContext context) {
		Collection<ConditionEvaluationReport.ConditionAndOutcomes> conditionAndOutcomes = ConditionEvaluationReport
			.get(context.getSourceApplicationContext().getBeanFactory())
			.getConditionAndOutcomesBySource()
			.values();
		return conditionAndOutcomes.iterator().next().iterator().next().getOutcome().getMessage();
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnGraphQlSchema
	static class TestingConfiguration {

		@Bean
		String success() {
			return "success";
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class CustomCustomizerConfiguration {

		@Bean
		GraphQlSourceBuilderCustomizer myBuilderCustomizer() {
			return (builder) -> {

			};
		}

	}

}
