/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.restart;

import java.lang.reflect.Method;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.loader.launch.FakeJarLauncher;
import org.springframework.util.ReflectionUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Tests for {@link MainMethod}.
 *
 * @author Phillip Webb
 */
class MainMethodTests {

	private static final ThreadLocal<MainMethod> mainMethod = new ThreadLocal<>();

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void threadMustNotBeNull() {
		assertThatIllegalArgumentException().isThrownBy(() -> new MainMethod(null))
			.withMessageContaining("'thread' must not be null");
	}

	@Test
	void validMainMethod() throws Exception {
		Method actualMain = Valid.class.getMethod("main", String[].class);
		MainMethod method = new TestThread(Valid::main).test();
		assertThat(method.getMethod()).isEqualTo(actualMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(actualMain.getDeclaringClass().getName());
	}

	@Test // gh-35214
	void nestedMainMethod() throws Exception {
		MainMethod method = new TestThread(Nested::main).test();
		Method nestedMain = Nested.class.getMethod("main", String[].class);
		assertThat(method.getMethod()).isEqualTo(nestedMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(nestedMain.getDeclaringClass().getName());
	}

	@Test // gh-39733
	void viaJarLauncher() throws Exception {
		FakeJarLauncher.action = (args) -> Valid.main(args);
		MainMethod method = new TestThread(FakeJarLauncher::main).test();
		Method expectedMain = Valid.class.getMethod("main", String[].class);
		assertThat(method.getMethod()).isEqualTo(expectedMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(expectedMain.getDeclaringClass().getName());
	}

	@Test
	void detectPublicMainMethod() throws Exception {
		Method actualMain = PublicMainMethod.class.getMethod("main", String[].class);
		MainMethod method = new TestThread(PublicMainMethod::main).test();
		assertThat(method.getMethod()).isEqualTo(actualMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(actualMain.getDeclaringClass().getName());
	}

	@Test
	void detectPublicParameterlessMainMethod() throws Exception {
		Method actualMain = PublicParameterlessMainMethod.class.getMethod("main");
		MainMethod method = new TestThread(PublicParameterlessMainMethod::main).test();
		assertThat(method.getMethod()).isEqualTo(actualMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(actualMain.getDeclaringClass().getName());
	}

	@Test
	void detectPackagePrivateMainMethod() throws Exception {
		Method actualMain = PackagePrivateMainMethod.class.getDeclaredMethod("main", String[].class);
		MainMethod method = new TestThread(PackagePrivateMainMethod::main).test();
		assertThat(method.getMethod()).isEqualTo(actualMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(actualMain.getDeclaringClass().getName());
	}

	@Test
	void detectPackagePrivateParameterlessMainMethod() throws Exception {
		Method actualMain = PackagePrivateParameterlessMainMethod.class.getDeclaredMethod("main");
		MainMethod method = new TestThread(PackagePrivateParameterlessMainMethod::main).test();
		assertThat(method.getMethod()).isEqualTo(actualMain);
		assertThat(method.getDeclaringClassName()).isEqualTo(actualMain.getDeclaringClass().getName());
	}

	@Test
	void nonStatic() {
		assertThatIllegalStateException()
			.isThrownBy(() -> new TestThread(() -> new NonStaticMainMethod().main()).test())
			.withMessageContaining("Unable to find main method");
	}

	static class TestThread extends Thread {

		private final Runnable runnable;

		private @Nullable Exception exception;

		private @Nullable MainMethod mainMethod;

		TestThread(Runnable runnable) {
			this.runnable = runnable;
		}

		MainMethod test() throws InterruptedException {
			start();
			join();
			if (this.exception != null) {
				ReflectionUtils.rethrowRuntimeException(this.exception);
			}
			MainMethod mainMethod = this.mainMethod;
			assertThat(mainMethod).isNotNull();
			return mainMethod;
		}

		@Override
		public void run() {
			try {
				this.runnable.run();
				this.mainMethod = MainMethodTests.mainMethod.get();
			}
			catch (Exception ex) {
				this.exception = ex;
			}
		}

	}

	public static class Valid {

		public static void main(String... args) {
			someOtherMethod();
		}

		private static void someOtherMethod() {
			mainMethod.set(new MainMethod());
		}

	}

	public static class Nested {

		public static void main(String... args) {
			mainMethod.set(new MainMethod());
			Valid.main(args);
		}

	}

	public static class PublicMainMethod {

		public static void main(String... args) {
			mainMethod.set(new MainMethod());
		}

	}

	public static class PublicParameterlessMainMethod {

		public static void main() {
			mainMethod.set(new MainMethod());
		}

	}

	public static class PackagePrivateMainMethod {

		static void main(String... args) {
			mainMethod.set(new MainMethod());
		}

	}

	public static class PackagePrivateParameterlessMainMethod {

		static void main() {
			mainMethod.set(new MainMethod());
		}

	}

	public static class NonStaticMainMethod {

		void main(String... args) {
			mainMethod.set(new MainMethod());
		}

	}

}
