/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jdbc.autoconfigure;

import java.sql.SQLException;

import oracle.ucp.config.PoolProperties;
import oracle.ucp.config.PoolPropertiesException;
import oracle.ucp.jdbc.PoolDataSourceImpl;
import oracle.ucp.util.OpaqueString;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.jdbc.DatabaseDriver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link OracleUcpJdbcConnectionDetailsBeanPostProcessor}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class OracleUcpJdbcConnectionDetailsBeanPostProcessorTests {

	@Test
	@SuppressWarnings("unchecked")
	void setUsernamePasswordUrlAndDriverClassName() throws SQLException {
		PoolDataSourceImpl dataSource = new PoolDataSourceImpl();
		dataSource.setURL("will-be-overwritten");
		dataSource.setUser("will-be-overwritten");
		dataSource.setPassword("will-be-overwritten");
		dataSource.setConnectionFactoryClassName("will-be-overwritten");
		new OracleUcpJdbcConnectionDetailsBeanPostProcessor(mock(ObjectProvider.class)).processDataSource(dataSource,
				new TestJdbcConnectionDetails());
		assertThat(dataSource.getURL()).isEqualTo("jdbc:customdb://customdb.example.com:12345/database-1");
		assertThat(dataSource.getUser()).isEqualTo("user-1");
		assertThat(dataSource).extracting("recentPoolProperties")
			.asInstanceOf(InstanceOfAssertFactories.type(PoolProperties.class))
			.extracting(this::getPassword)
			.isEqualTo("password-1");
		assertThat(dataSource.getConnectionFactoryClassName())
			.isEqualTo(DatabaseDriver.POSTGRESQL.getDriverClassName());
	}

	private String getPassword(PoolProperties poolProperties) {
		try {
			return ((OpaqueString) poolProperties.getPoolProperty("password")).get();
		}
		catch (PoolPropertiesException ex) {
			throw new IllegalStateException(ex);
		}
	}

}
