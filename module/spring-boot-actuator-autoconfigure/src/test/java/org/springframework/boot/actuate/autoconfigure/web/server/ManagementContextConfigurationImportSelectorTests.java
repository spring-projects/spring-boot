/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.boot.actuate.autoconfigure.web.ManagementContextConfiguration;
import org.springframework.boot.actuate.autoconfigure.web.ManagementContextType;
import org.springframework.boot.autoconfigure.condition.ConditionEvaluationReport;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ManagementContextConfigurationImportSelector}.
 *
 * @author Phillip Webb
 * @author Andy Wilkinson
 */
class ManagementContextConfigurationImportSelectorTests {

	@Test
	void selectImportsShouldOrderResult() {
		String[] imports = new TestManagementContextConfigurationsImportSelector(C.class, A.class, D.class, B.class)
			.selectImports(AnnotationMetadata.introspect(EnableChildContext.class));
		assertThat(imports).containsExactly(A.class.getName(), B.class.getName(), C.class.getName(), D.class.getName());
	}

	@Test
	void selectImportsFiltersChildOnlyConfigurationWhenUsingSameContext() {
		String[] imports = new TestManagementContextConfigurationsImportSelector(ChildOnly.class, SameOnly.class,
				A.class)
			.selectImports(AnnotationMetadata.introspect(EnableSameContext.class));
		assertThat(imports).containsExactlyInAnyOrder(SameOnly.class.getName(), A.class.getName());
	}

	@Test
	void selectImportsFiltersSameOnlyConfigurationWhenUsingChildContext() {
		String[] imports = new TestManagementContextConfigurationsImportSelector(ChildOnly.class, SameOnly.class,
				A.class)
			.selectImports(AnnotationMetadata.introspect(EnableChildContext.class));
		assertThat(imports).containsExactlyInAnyOrder(ChildOnly.class.getName(), A.class.getName());
	}

	@Test
	void selectImportsLoadsFromResources() {
		String[] imports = new ManagementContextConfigurationImportSelector(
				ManagementContextConfigurationImportSelector.class.getClassLoader(), null, null, null)
			.selectImports(AnnotationMetadata.introspect(EnableChildContext.class));
		Set<String> expected = new HashSet<>();
		ImportCandidates
			.load(ManagementContextConfiguration.class,
					ManagementContextConfigurationImportSelectorTests.class.getClassLoader())
			.forEach(expected::add);
		// Remove JerseySameManagementContextConfiguration, as it specifies
		// ManagementContextType.SAME and we asked for ManagementContextType.CHILD
		expected.remove(
				"org.springframework.boot.jersey.actuate.autoconfigure.web.JerseySameManagementContextConfiguration");
		assertThat(imports).containsExactlyInAnyOrderElementsOf(expected);
	}

	@Test
	@WithResource(
			name = "META-INF/spring/org.springframework.boot.actuate.autoconfigure.web.ManagementContextConfiguration.imports",
			content = """
					org.springframework.boot.actuate.autoconfigure.web.server.ManagementContextConfigurationImportSelectorTests$ChildOnly
					com.example.NonExistentManagementContextConfiguration
					""")
	@WithResource(name = "META-INF/spring-autoconfigure-metadata.properties",
			content = """
					org.springframework.boot.actuate.autoconfigure.web.server.ManagementContextConfigurationImportSelectorTests$ChildOnly=
					com.example.NonExistentManagementContextConfiguration=
					com.example.NonExistentManagementContextConfiguration.ConditionalOnClass=com.example.MissingType
					""")
	void selectImportsFiltersCandidatesBeforeReadingMetadata() {
		DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
		ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		String[] imports = new ManagementContextConfigurationImportSelector(classLoader, beanFactory,
				new MockEnvironment(), new DefaultResourceLoader())
			.selectImports(AnnotationMetadata.introspect(EnableChildContext.class));
		assertThat(imports).containsExactly(ChildOnly.class.getName());
		ConditionEvaluationReport report = ConditionEvaluationReport.get(beanFactory);
		assertThat(report.getConditionAndOutcomesBySource())
			.containsKey("com.example.NonExistentManagementContextConfiguration");
	}

	@Test
	void selectImportsCanBeUsedThroughEnableManagementContext() {
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.register(EnableChildContext.class);
			context.refresh();
			assertThat(context.getBeanDefinitionNames()).isNotEmpty();
		}
	}

	private static final class TestManagementContextConfigurationsImportSelector
			extends ManagementContextConfigurationImportSelector {

		private final List<String> factoryNames;

		private TestManagementContextConfigurationsImportSelector(Class<?>... classes) {
			super(ManagementContextConfigurationImportSelector.class.getClassLoader(), null, null, null);
			this.factoryNames = Stream.of(classes).map(Class::getName).toList();
		}

		@Override
		protected List<String> loadFactoryNames() {
			return this.factoryNames;
		}

	}

	@Order(1)
	static class A {

	}

	@Order(2)
	static class B {

	}

	@Order(3)
	static class C {

	}

	static class D {

	}

	@ManagementContextConfiguration(ManagementContextType.CHILD)
	static class ChildOnly {

	}

	@ManagementContextConfiguration(ManagementContextType.SAME)
	static class SameOnly {

	}

	@EnableManagementContext(ManagementContextType.CHILD)
	static class EnableChildContext {

	}

	@EnableManagementContext(ManagementContextType.SAME)
	static class EnableSameContext {

	}

}
