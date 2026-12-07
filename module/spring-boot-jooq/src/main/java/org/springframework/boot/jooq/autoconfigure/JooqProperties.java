/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jooq.autoconfigure;

import javax.sql.DataSource;

import org.jooq.SQLDialect;
import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

/**
 * Configuration properties for the jOOQ database library.
 *
 * @author Andreas Ahlenstorf
 * @author Michael Simons
 * @author Moritz Halbritter
 * @since 4.0.0
 */
@ConfigurationProperties("spring.jooq")
public class JooqProperties {

	/**
	 * SQL dialect to use. Auto-detected by default.
	 */
	private @Nullable SQLDialect sqlDialect;

	/**
	 * Location of the jOOQ config file.
	 */
	private @Nullable Resource config;

	public @Nullable SQLDialect getSqlDialect() {
		return this.sqlDialect;
	}

	public void setSqlDialect(@Nullable SQLDialect sqlDialect) {
		this.sqlDialect = sqlDialect;
	}

	public @Nullable Resource getConfig() {
		return this.config;
	}

	public void setConfig(@Nullable Resource config) {
		this.config = config;
	}

	/**
	 * Determine the {@link SQLDialect} to use based on this configuration and the primary
	 * {@link DataSource}.
	 * @param dataSource the data source
	 * @return the {@code SQLDialect} to use for that {@link DataSource}
	 */
	public SQLDialect determineSqlDialect(DataSource dataSource) {
		if (this.sqlDialect != null) {
			return this.sqlDialect;
		}
		return SqlDialectLookup.getDialect(dataSource);
	}

}
