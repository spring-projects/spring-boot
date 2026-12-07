/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.flyway.autoconfigure;

import org.flywaydb.core.Flyway;

/**
 * Strategy used to initialize {@link Flyway} migration. Custom implementations may be
 * registered as a {@code @Bean} to override the default migration behavior.
 *
 * @author Andreas Ahlenstorf
 * @author Phillip Webb
 * @since 4.0.0
 */
@FunctionalInterface
public interface FlywayMigrationStrategy {

	/**
	 * Trigger flyway migration.
	 * @param flyway the flyway instance
	 */
	void migrate(Flyway flyway);

}
