/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jdbc.autoconfigure;

import org.springframework.boot.jdbc.DatabaseDriver;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link JdbcConnectionDetails} used in tests.
 *
 * @author Moritz Halbritter
 */
class TestJdbcConnectionDetails implements JdbcConnectionDetails {

	@Override
	public String getJdbcUrl() {
		return "jdbc:customdb://customdb.example.com:12345/database-1";
	}

	@Override
	public String getUsername() {
		return "user-1";
	}

	@Override
	public String getPassword() {
		return "password-1";
	}

	@Override
	public String getDriverClassName() {
		String driverClassName = DatabaseDriver.POSTGRESQL.getDriverClassName();
		assertThat(driverClassName).isNotNull();
		return driverClassName;
	}

	@Override
	public String getXaDataSourceClassName() {
		String xaDataSourceClassName = DatabaseDriver.POSTGRESQL.getXaDataSourceClassName();
		assertThat(xaDataSourceClassName).isNotNull();
		return xaDataSourceClassName;
	}

}
