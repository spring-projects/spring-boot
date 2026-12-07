/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jpa.autoconfigure;

import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.data.envers.repository.config.EnableEnversRepositories;

/**
 * {@link ImportBeanDefinitionRegistrar} used to auto-configure Spring Data Envers
 * Repositories.
 *
 * @author Stefano Cordio
 */
class EnversRevisionRepositoriesRegistrar extends DataJpaRepositoriesRegistrar {

	@Override
	protected Class<?> getConfiguration() {
		return EnableEnversRepositoriesConfiguration.class;
	}

	@EnableEnversRepositories
	private static final class EnableEnversRepositoriesConfiguration {

	}

}
