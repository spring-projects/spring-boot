/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import org.testcontainers.containers.JdbcDatabaseContainer;

public class DatabaseContainerDatabaseConnectionDetails
		extends ContainerConnectionDetailsFactory<JdbcDatabaseContainer<?>, DatabaseConnectionDetails> {

	@Override
	protected DatabaseConnectionDetails getContainerConnectionDetails(
			ContainerConnectionSource<JdbcDatabaseContainer<?>> source) {
		return new TestDatabaseConnectionDetails(source);
	}

}
