/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTestImportTests.ImportedByContainingTests;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.test.context.NestedTestConfiguration;
import org.springframework.test.context.NestedTestConfiguration.EnclosingConfiguration;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SpringBootTest @SpringBootTest} with {@link Import @Import}.
 *
 * @author Andy Wilkinson
 */
@TestPropertySource(properties = "a=alpha")
@Import(ImportedByContainingTests.class)
class SpringBootTestImportTests {

	@Nested
	@SpringBootTest(classes = Config.class)
	@Import(ImportedByNestedTests.class)
	class NestedTests {

		@Autowired(required = false)
		private ImportedByContainingTests importedByContainingTests;

		@Autowired(required = false)
		private ImportedByNestedTests importedByNestedTests;

		@Autowired
		private Environment environment;

		@Test
		void sameClassImportIsHonored() {
			assertThat(this.importedByNestedTests).isNotNull();
		}

		@Test
		void containingClassImportIsHonored() {
			assertThat(this.importedByContainingTests).isNotNull();
		}

		@Test
		void containingClassTestPropertySourceIsHonored() {
			assertThat(this.environment.getProperty("a")).isEqualTo("alpha");
		}

	}

	@Nested
	@SpringBootTest(classes = Config.class)
	@Import(ImportedByNestedTests.class)
	@NestedTestConfiguration(EnclosingConfiguration.OVERRIDE)
	class OverrideNestedTests {

		@Autowired(required = false)
		private ImportedByContainingTests importedByContainingTests;

		@Autowired(required = false)
		private ImportedByNestedTests importedByNestedTests;

		@Autowired
		private Environment environment;

		@Test
		void sameClassImportIsHonored() {
			assertThat(this.importedByNestedTests).isNotNull();
		}

		@Test
		void containingClassImportIsNotInherited() {
			assertThat(this.importedByContainingTests).isNull();
		}

		@Test
		void containingClassTestPropertySourceIsNotInherited() {
			assertThat(this.environment.getProperty("a")).isNull();
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class Config {

	}

	static class ImportedByNestedTests {

	}

	static class ImportedByContainingTests {

	}

}
