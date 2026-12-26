/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.DockerComposeContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;
import org.springframework.boot.autoconfigure.service.connection.ConnectionDetailsFactory;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.testcontainers.lifecycle.TestcontainersLifecycleApplicationContextInitializer;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory.ContainerConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

/**
 * Tests for {@link ServiceConnectionAutoConfigurationRegistrar}.
 *
 * @author Daeho Kwon
 * @author Shashwat Singh
 */
class ServiceConnectionAutoConfigurationRegistrarTests {

	@Test
	void sslAnnotationOnBeanMethodShouldBeDetectedInContainerConnectionSource() {
		new ApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(ServiceConnectionAutoConfiguration.class))
			.withUserConfiguration(ContainerConfiguration.class)
			.run((context) -> {
				ContainerConnectionDetails<?> connectionDetails = (ContainerConnectionDetails<?>) context
					.getBean(DatabaseConnectionDetails.class);
				assertThat(connectionDetails.hasAnnotation(Ssl.class)).isTrue();
			});
	}

	@Test
	void composeBeanProvidesConnectionDetails() {
		new ApplicationContextRunner().withInitializer(new TestcontainersLifecycleApplicationContextInitializer())
			.withConfiguration(AutoConfigurations.of(ServiceConnectionAutoConfiguration.class))
			.withUserConfiguration(ComposeConfiguration.class)
			.run((context) -> {
				assertThat(context).hasSingleBean(DatabaseConnectionDetails.class);
				DatabaseConnectionDetails details = context.getBean(DatabaseConnectionDetails.class);
				ComposeContainer compose = context.getBean(ComposeContainer.class);
				then(compose).should(never()).getServicePort("db", 5432);
				assertThat(details.getJdbcUrl()).isEqualTo("jdbc:postgresql://db.example:54321/orders");
				then(compose).should().start();
			});
	}

	@Test
	void dockerComposeFieldProvidesConnectionDetails() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) new ServiceConnectionContextCustomizerFactory()
			.createContextCustomizer(ComposeFields.class, Collections.emptyList());
		new ApplicationContextRunner().withInitializer((context) -> customizer.customizeContext(context, mock()))
			.run((context) -> assertThat(context.getBean(DatabaseConnectionDetails.class).getJdbcUrl())
				.isEqualTo("jdbc:postgresql://compose.example:55432/orders"));
	}

	@Test
	void importedComposeFieldStartsOnceWhenReadingDynamicProperties() {
		new ApplicationContextRunner().withInitializer(new TestcontainersLifecycleApplicationContextInitializer())
			.withConfiguration(AutoConfigurations.of(ServiceConnectionAutoConfiguration.class))
			.withUserConfiguration(ImportedComposeConfiguration.class)
			.run((context) -> {
				assertThat(context.getBean(DatabaseConnectionDetails.class).getJdbcUrl())
					.isEqualTo("jdbc:postgresql://compose.example:55432/orders");
				assertThat(context.getEnvironment().getProperty("db.port")).isEqualTo("55432");
				assertThat(context.getEnvironment().getProperty("db.port")).isEqualTo("55432");
				then(ComposeFields.compose).should().start();
			});
	}

	@Test
	void composeSourceMatchesConnectionNameAndDetailsType() {
		ServiceConnectionContextCustomizer customizer = (ServiceConnectionContextCustomizer) new ServiceConnectionContextCustomizerFactory()
			.createContextCustomizer(ComposeFields.class, Collections.emptyList());
		ComposeContainerConnectionSource source = (ComposeContainerConnectionSource) customizer.getSources().get(0);
		assertThat(source.accepts("ORDERS", DatabaseConnectionDetails.class)).isTrue();
		assertThat(source.accepts("customers", DatabaseConnectionDetails.class)).isFalse();
		assertThat(source.accepts("orders", ConnectionDetails.class)).isFalse();
	}

	static class ComposeDatabaseConnectionDetailsFactory
			implements ConnectionDetailsFactory<ComposeContainerConnectionSource, DatabaseConnectionDetails> {

		@Override
		public @Nullable DatabaseConnectionDetails getConnectionDetails(ComposeContainerConnectionSource source) {
			if (!source.accepts("orders", DatabaseConnectionDetails.class)) {
				return null;
			}
			return () -> "jdbc:postgresql://%s:%d/orders".formatted(source.getServiceHost("db", 5432),
					source.getServicePort("db", 5432));
		}

	}

	@Configuration(proxyBeanMethods = false)
	static class ComposeConfiguration {

		@Bean
		@ServiceConnection(name = "orders", type = DatabaseConnectionDetails.class)
		ComposeContainer compose() {
			ComposeContainer compose = mock();
			given(compose.getServiceHost("db", 5432)).willReturn("db.example");
			given(compose.getServicePort("db", 5432)).willReturn(54321);
			return compose;
		}

	}

	static class ComposeFields {

		@ServiceConnection(name = "orders", type = DatabaseConnectionDetails.class)
		static final DockerComposeContainer<?> compose = mock();

		static {
			given(compose.getServiceHost("db", 5432)).willReturn("compose.example");
			given(compose.getServicePort("db", 5432)).willReturn(55432);
		}

		@DynamicPropertySource
		static void properties(DynamicPropertyRegistry registry) {
			registry.add("db.port", () -> compose.getServicePort("db", 5432));
		}

	}

	@Configuration(proxyBeanMethods = false)
	@ImportTestcontainers(ComposeFields.class)
	static class ImportedComposeConfiguration {

	}

	@Configuration(proxyBeanMethods = false)
	static class ContainerConfiguration {

		@Bean
		@ServiceConnection
		@Ssl
		PostgreSQLContainer container() {
			return mock();
		}

	}

}
