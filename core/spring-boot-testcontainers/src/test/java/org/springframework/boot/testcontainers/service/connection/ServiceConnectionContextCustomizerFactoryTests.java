/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Collections;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;

import org.springframework.context.support.GenericApplicationContext;
import org.springframework.test.context.ContextCustomizer;
import org.springframework.test.context.MergedContextConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link ServiceConnectionContextCustomizerFactory}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class ServiceConnectionContextCustomizerFactoryTests {

	private final ServiceConnectionContextCustomizerFactory factory = new ServiceConnectionContextCustomizerFactory();

	@Test
	void createContextCustomizerWhenNoServiceConnectionsReturnsCustomizerToApplyInitializer() {
		ContextCustomizer customizer = this.factory.createContextCustomizer(NoServiceConnections.class,
				Collections.emptyList());
		assertThat(customizer).isNotNull();
		GenericApplicationContext context = new GenericApplicationContext();
		int initialNumberOfPostProcessors = context.getBeanFactoryPostProcessors().size();
		MergedContextConfiguration mergedConfig = mock(MergedContextConfiguration.class);
		customizer.customizeContext(context, mergedConfig);
		assertThat(context.getBeanFactoryPostProcessors()).hasSize(initialNumberOfPostProcessors + 1);
	}

	@Test
	void createContextCustomizerWhenClassHasServiceConnectionsReturnsCustomizer() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(ServiceConnections.class, Collections.emptyList());
		assertThat(customizer).isNotNull();
		assertThat(customizer.getSources()).hasSize(2);
	}

	@Test
	void createContextCustomizerWhenEnclosingClassHasServiceConnectionsReturnsCustomizer() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(ServiceConnections.NestedClass.class, Collections.emptyList());
		assertThat(customizer).isNotNull();
		assertThat(customizer.getSources()).hasSize(3);
	}

	@Test
	void createContextCustomizerWhenInterfaceHasServiceConnectionsReturnsCustomizer() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(ServiceConnectionsInterface.class, Collections.emptyList());
		assertThat(customizer).isNotNull();
		assertThat(customizer.getSources()).hasSize(2);
	}

	@Test
	void createContextCustomizerWhenSuperclassHasServiceConnectionsReturnsCustomizer() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(ServiceConnectionsSubclass.class, Collections.emptyList());
		assertThat(customizer).isNotNull();
		assertThat(customizer.getSources()).hasSize(2);
	}

	@Test
	void createContextCustomizerWhenImplementedInterfaceHasServiceConnectionsReturnsCustomizer() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(ServiceConnectionsImpl.class, Collections.emptyList());
		assertThat(customizer).isNotNull();
		assertThat(customizer.getSources()).hasSize(2);
	}

	@Test
	void createContextCustomizerWhenInheritedImplementedInterfaceHasServiceConnectionsReturnsCustomizer() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(ServiceConnectionsImplSubclass.class, Collections.emptyList());
		assertThat(customizer).isNotNull();
		assertThat(customizer.getSources()).hasSize(2);
	}

	@Test
	void createContextCustomizerWhenClassHasNonStaticServiceConnectionFailsWithHelpfulException() {
		assertThatIllegalStateException().isThrownBy(
				() -> this.factory.createContextCustomizer(NonStaticServiceConnection.class, Collections.emptyList()))
			.withMessage("@ServiceConnection field 'service' must be static");

	}

	@Test
	void createContextCustomizerWhenClassHasAnnotationOnNonConnectionFieldFailsWithHelpfulException() {
		assertThatIllegalStateException()
			.isThrownBy(() -> this.factory.createContextCustomizer(ServiceConnectionOnWrongFieldType.class,
					Collections.emptyList()))
			.withMessage("Field 'service2' in " + ServiceConnectionOnWrongFieldType.class.getName()
					+ " must be a Testcontainers container or Compose environment");
	}

	@Test
	void createContextCustomizerCreatesCustomizerSourceWithSensibleBeanNameSuffix() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(SingleServiceConnection.class, Collections.emptyList());
		AbstractContainerConnectionSource<?> source = customizer.getSources().get(0);
		assertThat(source.getBeanNameSuffix()).isEqualTo("test");
	}

	@Test
	void createContextCustomizerCreatesCustomizerSourceWithSensibleOrigin() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(SingleServiceConnection.class, Collections.emptyList());
		AbstractContainerConnectionSource<?> source = customizer.getSources().get(0);
		assertThat(source.getOrigin())
			.hasToString("ServiceConnectionContextCustomizerFactoryTests.SingleServiceConnection.service1");
	}

	@Test
	void createContextCustomizerCreatesCustomizerSourceWithSensibleToString() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) this.factory
			.createContextCustomizer(SingleServiceConnection.class, Collections.emptyList());
		AbstractContainerConnectionSource<?> source = customizer.getSources().get(0);
		assertThat(source).hasToString(
				"@ServiceConnection source for ServiceConnectionContextCustomizerFactoryTests.SingleServiceConnection.service1");
	}

	static class NoServiceConnections {

	}

	static class SingleServiceConnection {

		@ServiceConnection
		private static GenericContainer<?> service1 = new MockContainer();

	}

	static class ServiceConnections {

		@ServiceConnection
		private static Container<?> service1 = new MockContainer();

		@ServiceConnection
		private static Container<?> service2 = new MockContainer();

		@Nested
		class NestedClass {

			@ServiceConnection
			private static Container<?> service3 = new MockContainer();

		}

	}

	interface ServiceConnectionsInterface {

		@ServiceConnection
		Container<?> service1 = new MockContainer();

		@ServiceConnection
		Container<?> service2 = new MockContainer();

		default void dummy() {
		}

	}

	static class ServiceConnectionsSubclass extends ServiceConnections {

	}

	static class ServiceConnectionsImpl implements ServiceConnectionsInterface {

	}

	static class ServiceConnectionsImplSubclass extends ServiceConnectionsImpl {

	}

	static class NonStaticServiceConnection {

		@ServiceConnection
		private Container<?> service = new MockContainer("example");

	}

	static class ServiceConnectionOnWrongFieldType {

		@ServiceConnection
		private static InputStream service2 = new ByteArrayInputStream(new byte[0]);

	}

	static class MockContainer extends GenericContainer<MockContainer> {

		private final String dockerImageName;

		MockContainer() {
			this("example");
		}

		MockContainer(String dockerImageName) {
			super(dockerImageName);
			this.dockerImageName = dockerImageName;
		}

		@Override
		public String getDockerImageName() {
			return this.dockerImageName;
		}

	}

}
