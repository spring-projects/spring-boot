/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.gradle.plugin;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashSet;
import java.util.Set;

import org.gradle.testkit.runner.BuildResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledForJreRange;
import org.junit.jupiter.api.condition.JRE;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.boot.gradle.testkit.PluginClasspathGradleBuild;
import org.springframework.boot.testsupport.BuildOutput;
import org.springframework.boot.testsupport.gradle.testkit.GradleBuild;
import org.springframework.boot.testsupport.gradle.testkit.GradleBuildExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link KotlinPluginAction}.
 *
 * @author Andy Wilkinson
 */
@DisabledForJreRange(min = JRE.JAVA_20)
@ExtendWith(GradleBuildExtension.class)
class KotlinPluginActionIntegrationTests {

	GradleBuild gradleBuild = new PluginClasspathGradleBuild(new BuildOutput(getClass())).kotlin();

	@Test
	void noKotlinVersionPropertyWithoutKotlinPlugin() {
		assertThat(this.gradleBuild.build("kotlinVersion").getOutput()).contains("Kotlin version: none");
	}

	@Test
	void kotlinVersionPropertyIsSet() {
		expectConfigurationCacheRequestedDeprecationWarning();
		String output = this.gradleBuild.build("kotlinVersion", "dependencies", "--configuration", "compileClasspath")
			.getOutput();
		assertThat(output).containsPattern("Kotlin version: [0-9]\\.[0-9]\\.[0-9]+");
	}

	@Test
	void kotlinCompileTasksUseJavaParametersFlagByDefault() {
		expectConfigurationCacheRequestedDeprecationWarning();
		assertThat(this.gradleBuild.build("kotlinCompileTasksJavaParameters").getOutput())
			.contains("compileKotlin java parameters: true")
			.contains("compileTestKotlin java parameters: true");
	}

	@Test
	void kotlinCompileTasksCanOverrideDefaultJavaParametersFlag() {
		expectConfigurationCacheRequestedDeprecationWarning();
		assertThat(this.gradleBuild.build("kotlinCompileTasksJavaParameters").getOutput())
			.contains("compileKotlin java parameters: false")
			.contains("compileTestKotlin java parameters: false");
	}

	@Test
	void taskConfigurationIsAvoided() throws IOException {
		expectConfigurationCacheRequestedDeprecationWarning();
		BuildResult result = this.gradleBuild.build("help");
		String output = result.getOutput();
		BufferedReader reader = new BufferedReader(new StringReader(output));
		String line;
		Set<String> configured = new HashSet<>();
		while ((line = reader.readLine()) != null) {
			if (line.startsWith("Configuring :")) {
				configured.add(line.substring("Configuring :".length()));
			}
		}
		assertThat(configured).containsExactlyInAnyOrder("help", "clean");
	}

	@Test
	void compileAotJavaHasTransitiveRuntimeDependenciesOnItsClasspathWhenUsingKotlin() {
		expectConfigurationCacheRequestedDeprecationWarning();
		expectResolvableUsageIsAlreadyAllowedWarning();
		String output = this.gradleBuild.build("compileAotJavaClasspath").getOutput();
		assertThat(output).contains(String.join(File.separator, "org", "jboss", "logging", "jboss-logging"));
	}

	@Test
	void compileAotTestJavaHasTransitiveRuntimeDependenciesOnItsClasspathWhenUsingKotlin() {
		expectConfigurationCacheRequestedDeprecationWarning();
		expectResolvableUsageIsAlreadyAllowedWarning();
		String output = this.gradleBuild.build("compileAotTestJavaClasspath").getOutput();
		assertThat(output).contains(String.join(File.separator, "org", "jboss", "logging", "jboss-logging"));
	}

	private void expectConfigurationCacheRequestedDeprecationWarning() {
		this.gradleBuild.expectDeprecationWarningsWithAtLeastVersion("8.14")
			.expectDeprecationMessages("The StartParameter.isConfigurationCacheRequested property has been deprecated");
	}

	private void expectResolvableUsageIsAlreadyAllowedWarning() {
		this.gradleBuild.expectDeprecationWarningsWithAtLeastVersion("8.4")
			.expectDeprecationMessages("The resolvable usage is already allowed on configuration "
					+ "':aotRuntimeClasspath'. This behavior has been deprecated.");
	}

}
