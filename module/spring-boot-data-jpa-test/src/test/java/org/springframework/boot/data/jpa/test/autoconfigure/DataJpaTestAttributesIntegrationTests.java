/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jpa.test.autoconfigure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.core.env.Environment;
import org.springframework.data.repository.config.BootstrapMode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for non-default attributes of {@link DataJpaTest @DataJpaTest}.
 *
 * @author Artsiom Yudovin
 * @author Scott Frederick
 */
@DataJpaTest(properties = "spring.profiles.active=test", bootstrapMode = BootstrapMode.DEFERRED)
@ImportAutoConfiguration(TaskExecutionAutoConfiguration.class)
class DataJpaTestAttributesIntegrationTests {

	@Autowired
	private Environment environment;

	@Test
	void environmentWithNewProfile() {
		assertThat(this.environment.getActiveProfiles()).containsExactly("test");
	}

	@Test
	void bootstrapModeIsSet() {
		assertThat(this.environment.getProperty("spring.data.jpa.repositories.bootstrap-mode"))
			.isEqualTo(BootstrapMode.DEFERRED.name());
	}

}
