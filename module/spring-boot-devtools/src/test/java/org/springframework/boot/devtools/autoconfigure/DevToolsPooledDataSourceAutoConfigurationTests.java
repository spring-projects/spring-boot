/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.autoconfigure;

import java.io.File;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.apache.derby.jdbc.EmbeddedDriver;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.boot.jdbc.DataSourceUnwrapper;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * Tests for {@link DevToolsDataSourceAutoConfiguration} with a pooled data source.
 *
 * @author Andy Wilkinson
 */
class DevToolsPooledDataSourceAutoConfigurationTests extends AbstractDevToolsDataSourceAutoConfigurationTests {

	@BeforeEach
	void before(@TempDir File tempDir) {
		System.setProperty("derby.stream.error.file", new File(tempDir, "derby.log").getAbsolutePath());
	}

	@AfterEach
	void after() {
		System.clearProperty("derby.stream.error.file");
	}

	@Test
	void autoConfiguredInMemoryDataSourceIsShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(
				() -> createContext(DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should().execute("SHUTDOWN");
		}
	}

	@Test
	void autoConfiguredExternalDataSourceIsNotShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(() -> createContext("org.postgresql.Driver",
				DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should(never()).execute("SHUTDOWN");
		}
	}

	@Test
	void h2ServerIsNotShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(() -> createContext("org.h2.Driver",
				"jdbc:h2:hsql://localhost", DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should(never()).execute("SHUTDOWN");
		}
	}

	@Test
	void inMemoryH2IsShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(() -> createContext("org.h2.Driver",
				"jdbc:h2:mem:test", DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should().execute("SHUTDOWN");
		}
	}

	@Test
	void hsqlServerIsNotShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(() -> createContext("org.hsqldb.jdbcDriver",
				"jdbc:hsqldb:hsql://localhost", DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should(never()).execute("SHUTDOWN");
		}
	}

	@Test
	void inMemoryHsqlIsShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(() -> createContext("org.hsqldb.jdbcDriver",
				"jdbc:hsqldb:mem:test", DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should().execute("SHUTDOWN");
		}
	}

	@Test
	@Deprecated(since = "4.1.0", forRemoval = true)
	void derbyClientIsNotShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(
				() -> createContext("org.apache.derby.jdbc.ClientDriver", "jdbc:derby://localhost",
						DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			Statement statement = configureDataSourceBehavior(context.getBean(DataSource.class));
			context.close();
			then(statement).should(never()).execute("SHUTDOWN");
		}
	}

	@Test
	@Deprecated(since = "4.1.0", forRemoval = true)
	void inMemoryDerbyIsShutdown() throws Exception {
		try (ConfigurableApplicationContext context = getContext(
				() -> createContext("org.apache.derby.jdbc.EmbeddedDriver", "jdbc:derby:memory:test;create=true",
						DataSourceAutoConfiguration.class, DataSourceSpyConfiguration.class))) {
			HikariDataSource dataSource = Objects
				.requireNonNull(DataSourceUnwrapper.unwrap(context.getBean(DataSource.class), HikariDataSource.class));
			JdbcTemplate jdbc = new JdbcTemplate(dataSource);
			jdbc.execute("SELECT 1 FROM SYSIBM.SYSDUMMY1");
			HikariPoolMXBean pool = dataSource.getHikariPoolMXBean();
			// Prevent a race between Hikari's initialization and Derby shutdown
			Awaitility.await()
				.atMost(Duration.ofSeconds(30))
				.until(pool::getIdleConnections, (idle) -> idle == dataSource.getMinimumIdle());
			context.close();
			// Connect should fail as DB no longer exists
			assertThatExceptionOfType(SQLException.class).isThrownBy(() -> connect("jdbc:derby:memory:test"))
				.satisfies((ex) -> assertThat(ex.getSQLState()).isEqualTo("XJ004"));
			// Shut Derby down fully so that it closes its log file
			assertThatExceptionOfType(SQLException.class).isThrownBy(() -> connect("jdbc:derby:;shutdown=true"));
		}
	}

	private void connect(String jdbcUrl) throws SQLException {
		new EmbeddedDriver().connect(jdbcUrl, new Properties()).close();
	}

}
