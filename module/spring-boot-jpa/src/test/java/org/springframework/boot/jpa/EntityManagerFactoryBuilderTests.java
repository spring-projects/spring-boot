/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jpa;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.sql.DataSource;

import jakarta.persistence.spi.PersistenceProvider;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.orm.jpa.persistenceunit.PersistenceUnitPostProcessor;
import org.springframework.orm.jpa.vendor.AbstractJpaVendorAdapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link EntityManagerFactoryBuilder}.
 *
 * @author Stephane Nicoll
 */
class EntityManagerFactoryBuilderTests {

	@Test
	void setPersistenceUnitPostProcessorsWhenEmpty() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		PersistenceUnitPostProcessor postProcessor = mock();
		PersistenceUnitPostProcessor postProcessor2 = mock();
		builder.setPersistenceUnitPostProcessors(postProcessor, postProcessor2);
		assertThat(builder).extracting("persistenceUnitPostProcessors")
			.asInstanceOf(InstanceOfAssertFactories.LIST)
			.containsExactly(postProcessor, postProcessor2);
	}

	@Test
	void addPersistenceUnitPostProcessorsWhenEmpty() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		PersistenceUnitPostProcessor postProcessor = mock();
		PersistenceUnitPostProcessor postProcessor2 = mock();
		builder.addPersistenceUnitPostProcessors(postProcessor, postProcessor2);
		assertThat(builder).extracting("persistenceUnitPostProcessors")
			.asInstanceOf(InstanceOfAssertFactories.LIST)
			.containsExactly(postProcessor, postProcessor2);
	}

	@Test
	void setPersistenceUnitPostProcessorsWhenNotEmpty() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		PersistenceUnitPostProcessor postProcessor = mock();
		builder.addPersistenceUnitPostProcessors(postProcessor);
		PersistenceUnitPostProcessor postProcessor2 = mock();
		PersistenceUnitPostProcessor postProcessor3 = mock();
		builder.setPersistenceUnitPostProcessors(postProcessor2, postProcessor3);
		assertThat(builder).extracting("persistenceUnitPostProcessors")
			.asInstanceOf(InstanceOfAssertFactories.LIST)
			.containsExactly(postProcessor2, postProcessor3);
	}

	@Test
	void addPersistenceUnitPostProcessorsWhenNotEmpty() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		PersistenceUnitPostProcessor postProcessor = mock();
		builder.addPersistenceUnitPostProcessors(postProcessor);
		PersistenceUnitPostProcessor postProcessor2 = mock();
		builder.addPersistenceUnitPostProcessors(postProcessor2);
		assertThat(builder).extracting("persistenceUnitPostProcessors")
			.asInstanceOf(InstanceOfAssertFactories.LIST)
			.containsExactly(postProcessor, postProcessor2);
	}

	@Test
	void requireBootstrapExecutorWhenExecutorProvidedDoesNotThrow() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		builder.requireBootstrapExecutor(() -> new IllegalStateException("BAD"));
		builder.setBootstrapExecutor(new SimpleAsyncTaskExecutor());
		DataSource dataSource = mock();
		assertThatNoException().isThrownBy(builder.dataSource(dataSource)::build);
	}

	/**
	 * @deprecated since 4.1.1 for removal in 4.3.0
	 */
	@Test
	@Deprecated(since = "4.1.1", forRemoval = true)
	@SuppressWarnings("removal")
	void requireBootstrapExecutorWhenFallbackExecutorProvidesExecutorDoesNotThrow() {
		Function<DataSource, Map<String, ?>> jpaPropertiesFactory = (dataSource) -> Collections.emptyMap();
		EntityManagerFactoryBuilder builder = new EntityManagerFactoryBuilder(new TestJpaVendorAdapter(),
				jpaPropertiesFactory, null, null, new SimpleAsyncTaskExecutor());
		builder.requireBootstrapExecutor(() -> new IllegalStateException("BAD"));
		DataSource dataSource = mock();
		assertThatNoException().isThrownBy(builder.dataSource(dataSource)::build);
	}

	@Test
	void requireBootstrapExecutorWhenExecutorAndNoFallbackExecutorThrowsException() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		builder.requireBootstrapExecutor(() -> new IllegalStateException("BAD"));
		DataSource dataSource = mock();
		assertThatIllegalStateException().isThrownBy(builder.dataSource(dataSource)::build).withMessage("BAD");
	}

	@Test
	void requireBootstrapExecutorWhenSupplierReturnsNullExecutorAndNoFallbackExecutorThrowsException() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder();
		builder.requireBootstrapExecutor(() -> null);
		DataSource dataSource = mock();
		assertThatIllegalStateException().isThrownBy(builder.dataSource(dataSource)::build)
			.withMessage("A bootstrap executor is required");
	}

	@Test
	void requireBootstrapExecutorWhenFallbackExecutorSupplierProvidesExecutorDoesNotThrow() {
		EntityManagerFactoryBuilder builder = createEmptyBuilder(SimpleAsyncTaskExecutor::new);
		builder.requireBootstrapExecutor(() -> new IllegalStateException("BAD"));
		DataSource dataSource = mock();
		assertThatNoException().isThrownBy(builder.dataSource(dataSource)::build);
	}

	@Test
	void fallbackExecutorSupplierIsNotInvokedWhenBootstrapExecutorNotRequired() {
		AtomicBoolean invoked = new AtomicBoolean();
		EntityManagerFactoryBuilder builder = createEmptyBuilder(() -> {
			invoked.set(true);
			return new SimpleAsyncTaskExecutor();
		});
		DataSource dataSource = mock();
		builder.dataSource(dataSource).build();
		assertThat(invoked).isFalse();
	}

	private EntityManagerFactoryBuilder createEmptyBuilder() {
		return createEmptyBuilder(() -> null);
	}

	private EntityManagerFactoryBuilder createEmptyBuilder(
			Supplier<? extends @Nullable AsyncTaskExecutor> fallbackBootstrapExecutorSupplier) {
		Function<DataSource, Map<String, ?>> jpaPropertiesFactory = (dataSource) -> Collections.emptyMap();
		return new EntityManagerFactoryBuilder(new TestJpaVendorAdapter(), jpaPropertiesFactory, null, null,
				fallbackBootstrapExecutorSupplier);
	}

	static class TestJpaVendorAdapter extends AbstractJpaVendorAdapter {

		@Override
		public PersistenceProvider getPersistenceProvider() {
			return mock();
		}

	}

}
