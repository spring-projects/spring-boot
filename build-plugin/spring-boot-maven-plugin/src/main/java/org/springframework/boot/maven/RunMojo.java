/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.maven;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.inject.Inject;

import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Execute;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.plugins.annotations.ResolutionScope;
import org.apache.maven.toolchain.ToolchainManager;
import org.jspecify.annotations.Nullable;

import org.springframework.boot.loader.tools.RunProcess;

/**
 * Run an application in place.
 *
 * @author Phillip Webb
 * @author Dmytro Nosan
 * @author Stephane Nicoll
 * @author Andy Wilkinson
 * @since 1.0.0
 */
@Mojo(name = "run", requiresProject = true, defaultPhase = LifecyclePhase.VALIDATE,
		requiresDependencyResolution = ResolutionScope.TEST)
@Execute(phase = LifecyclePhase.TEST_COMPILE)
public class RunMojo extends AbstractRunMojo {

	/**
	 * Whether the JVM's launch should be optimized.
	 * @since 2.2.0
	 */
	@Parameter(property = "spring-boot.run.optimizedLaunch", defaultValue = "true")
	private boolean optimizedLaunch;

	/**
	 * Flag to include the test classpath when running.
	 * @since 1.3.0
	 * @deprecated since 4.2.0 for removal in 4.4.0 in favor of {@code testClasspath}
	 */
	@Parameter(property = "spring-boot.run.useTestClasspath")
	@Deprecated(since = "4.2.0", forRemoval = true)
	private @Nullable Boolean useTestClasspath;

	/**
	 * Strategy to determine how the test classpath should be included when running the
	 * application. Available values are {@code off} to not include the test classpath at
	 * all, {@code dependencies} to include only dependencies with test scope, and
	 * {@code all} to include the full test classpath (test classes and dependencies with
	 * test scope).
	 * @since 4.2.0
	 */
	@Parameter(property = "spring-boot.run.testClasspath", defaultValue = "off")
	private String testClasspath = "off";

	private @Nullable TestClasspath resolvedTestClasspath;

	@Inject
	public RunMojo(ToolchainManager toolchainManager) {
		super(toolchainManager);
	}

	@Override
	protected RunArguments resolveJvmArguments() {
		RunArguments jvmArguments = super.resolveJvmArguments();
		if (this.optimizedLaunch) {
			jvmArguments.getArgs().addFirst("-XX:TieredStopAtLevel=1");
		}
		return jvmArguments;
	}

	@Override
	protected void run(JavaProcessExecutor processExecutor, File workingDirectory, List<String> args,
			Map<String, String> environmentVariables) throws MojoExecutionException, MojoFailureException {
		processExecutor
			.withRunProcessCustomizer(
					(runProcess) -> Runtime.getRuntime().addShutdownHook(new Thread(new RunProcessKiller(runProcess))))
			.run(workingDirectory, args, environmentVariables);
	}

	@Override
	protected TestClasspath testClasspath() {
		if (this.resolvedTestClasspath == null) {
			if (this.useTestClasspath != null) {
				getLog().warn("useTestClasspath is deprecated, use testClasspath instead.");
				this.resolvedTestClasspath = (this.useTestClasspath) ? TestClasspath.DEPENDENCIES : TestClasspath.OFF;
			}
			else {
				this.resolvedTestClasspath = TestClasspath.valueOf(this.testClasspath.toUpperCase(Locale.ROOT));
			}
		}
		return this.resolvedTestClasspath;
	}

	private static final class RunProcessKiller implements Runnable {

		private final RunProcess runProcess;

		private RunProcessKiller(RunProcess runProcess) {
			this.runProcess = runProcess;
		}

		@Override
		public void run() {
			this.runProcess.kill();
		}

	}

}
