/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jpa.autoconfigure;

import org.junit.jupiter.api.Test;

import org.springframework.boot.data.jpa.autoconfigure.domain.country.CountryRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link DataJpaRepositoriesAutoConfiguration} with Spring Data Envers on the
 * classpath.
 *
 * @author Stefano Cordio
 */
class DataJpaRepositoriesWithEnversRevisionAutoConfigurationTests
		extends AbstractDataJpaRepositoriesAutoConfigurationTests {

	@Test
	void autoConfigurationShouldSucceedWithRevisionRepository() {
		this.contextRunner.withUserConfiguration(RevisionRepositoryConfiguration.class)
			.run((context) -> assertThat(context).hasSingleBean(CountryRepository.class));
	}

}
