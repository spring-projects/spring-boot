/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.docs.flyway;

import java.util.List;

import javax.sql.DataSource;

import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.docs.MockMvcEndpointDocumentationTests;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.flyway.actuate.endpoint.FlywayEndpoint;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;

/**
 * Tests for generating documentation describing the {@link FlywayEndpoint}.
 *
 * @author Andy Wilkinson
 */
@TestPropertySource(properties = "spring.flyway.locations=classpath:org/springframework/boot/actuate/docs/flyway")
class FlywayEndpointDocumentationTests extends MockMvcEndpointDocumentationTests {

	@Test
	void flyway() {
		assertThat(this.mvc.get().uri("/actuator/flyway")).hasStatusOk()
			.apply(MockMvcRestDocumentation.document("flyway",
					responseFields(fieldWithPath("contexts").description("Application contexts keyed by id"),
							fieldWithPath("contexts.*.flywayBeans.*.migrations")
								.description("Migrations performed by the Flyway instance, keyed by Flyway bean name."))
						.andWithPrefix("contexts.*.flywayBeans.*.migrations.[].", migrationFieldDescriptors())
						.and(parentIdField())));
	}

	private List<FieldDescriptor> migrationFieldDescriptors() {
		return List.of(fieldWithPath("checksum").description("Checksum of the migration, if any.").optional(),
				fieldWithPath("description").description("Description of the migration, if any.").optional(),
				fieldWithPath("executionTime").description("Execution time in milliseconds of an applied migration.")
					.optional(),
				fieldWithPath("installedBy").description("User that installed the applied migration, if any.")
					.optional(),
				fieldWithPath("installedOn")
					.description("Timestamp of when the applied migration was installed, if any.")
					.optional(),
				fieldWithPath("installedRank")
					.description("Rank of the applied migration, if any. Later migrations have higher ranks.")
					.optional(),
				fieldWithPath("script").description("Name of the script used to execute the migration, if any.")
					.optional(),
				fieldWithPath("state")
					.description("State of the migration. (" + describeEnumValues(MigrationState.class) + ")"),
				fieldWithPath("type").description("Type of the migration."),
				fieldWithPath("version").description("Version of the database after applying the migration, if any.")
					.optional());
	}

	@Configuration(proxyBeanMethods = false)
	@ImportAutoConfiguration(FlywayAutoConfiguration.class)
	static class TestConfiguration {

		@Bean
		DataSource dataSource() {
			return new EmbeddedDatabaseBuilder().generateUniqueName(true)
				.setType(EmbeddedDatabaseConnection.get(getClass().getClassLoader()).getType())
				.build();
		}

		@Bean
		FlywayEndpoint endpoint(ApplicationContext context) {
			return new FlywayEndpoint(context);
		}

	}

}
