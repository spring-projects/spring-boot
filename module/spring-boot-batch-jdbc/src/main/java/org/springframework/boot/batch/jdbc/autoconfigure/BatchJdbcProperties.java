/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.batch.jdbc.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.batch.infrastructure.support.DatabaseType;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.init.DatabaseInitializationProperties;
import org.springframework.transaction.annotation.Isolation;

/**
 * Configuration properties for Spring Batch using a JDBC store.
 *
 * @author Stephane Nicoll
 * @author Yanming Zhou
 * @since 4.0.0
 */
@ConfigurationProperties("spring.batch.jdbc")
public class BatchJdbcProperties extends DatabaseInitializationProperties {

	private static final String DEFAULT_SCHEMA_LOCATION = "classpath:org/springframework/"
			+ "batch/core/schema-@@platform@@.sql";

	/**
	 * Database type to use. Detected from the DataSource by default.
	 */
	private @Nullable DatabaseType databaseType;

	/**
	 * Whether to validate the transaction state.
	 */
	private boolean validateTransactionState = true;

	/**
	 * Transaction isolation level to use when creating job meta-data for new jobs.
	 */
	private @Nullable Isolation isolationLevelForCreate;

	/**
	 * Table prefix for all the batch meta-data tables.
	 */
	private @Nullable String tablePrefix;

	public @Nullable DatabaseType getDatabaseType() {
		return this.databaseType;
	}

	public void setDatabaseType(@Nullable DatabaseType databaseType) {
		this.databaseType = databaseType;
	}

	public boolean isValidateTransactionState() {
		return this.validateTransactionState;
	}

	public void setValidateTransactionState(boolean validateTransactionState) {
		this.validateTransactionState = validateTransactionState;
	}

	public @Nullable Isolation getIsolationLevelForCreate() {
		return this.isolationLevelForCreate;
	}

	public void setIsolationLevelForCreate(@Nullable Isolation isolationLevelForCreate) {
		this.isolationLevelForCreate = isolationLevelForCreate;
	}

	public @Nullable String getTablePrefix() {
		return this.tablePrefix;
	}

	public void setTablePrefix(@Nullable String tablePrefix) {
		this.tablePrefix = tablePrefix;
	}

	@Override
	public String getDefaultSchemaLocation() {
		return DEFAULT_SCHEMA_LOCATION;
	}

}
