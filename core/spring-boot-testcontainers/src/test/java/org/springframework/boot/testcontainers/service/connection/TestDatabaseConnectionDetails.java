/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import org.testcontainers.containers.JdbcDatabaseContainer;

import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory.ContainerConnectionDetails;

class TestDatabaseConnectionDetails extends ContainerConnectionDetails<JdbcDatabaseContainer<?>>
		implements DatabaseConnectionDetails {

	TestDatabaseConnectionDetails(ContainerConnectionSource<JdbcDatabaseContainer<?>> source) {
		super(source);
	}

	@Override
	public String getJdbcUrl() {
		return getContainer().getJdbcUrl();
	}

	JdbcDatabaseContainer<?> callGetContainer() {
		return super.getContainer();
	}

}
