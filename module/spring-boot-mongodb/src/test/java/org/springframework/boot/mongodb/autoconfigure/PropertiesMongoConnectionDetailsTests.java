/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mongodb.autoconfigure;

import java.util.List;

import com.mongodb.ConnectionString;
import com.mongodb.MongoCredential;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.boot.ssl.DefaultSslBundleRegistry;
import org.springframework.boot.ssl.SslBundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link PropertiesMongoConnectionDetails}.
 *
 * @author Christoph Dreis
 * @author Scott Frederick
 * @author Moritz Halbritter
 * @author Jialin Chen
 */
class PropertiesMongoConnectionDetailsTests {

	private MongoProperties properties;

	private DefaultSslBundleRegistry sslBundleRegistry;

	private PropertiesMongoConnectionDetails connectionDetails;

	@BeforeEach
	void setUp() {
		this.properties = new MongoProperties();
		this.sslBundleRegistry = new DefaultSslBundleRegistry();
		this.connectionDetails = new PropertiesMongoConnectionDetails(this.properties, this.sslBundleRegistry);
	}

	@Test
	void credentialsCanBeConfiguredWithUsername() {
		this.properties.setUsername("user");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getUsername()).isEqualTo("user");
		assertThat(connectionString.getPassword()).isEmpty();
		MongoCredential credential = connectionString.getCredential();
		assertThat(credential).isNotNull();
		assertThat(credential.getUserName()).isEqualTo("user");
		assertThat(credential.getPassword()).isEmpty();
		assertThat(credential.getSource()).isEqualTo("test");
	}

	@Test
	void credentialsCanBeConfiguredWithUsernameAndPassword() {
		this.properties.setUsername("user");
		this.properties.setPassword("secret".toCharArray());
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getUsername()).isEqualTo("user");
		assertThat(connectionString.getPassword()).isEqualTo("secret".toCharArray());
		MongoCredential credential = connectionString.getCredential();
		assertThat(credential).isNotNull();
		assertThat(credential.getUserName()).isEqualTo("user");
		assertThat(credential.getPassword()).isEqualTo("secret".toCharArray());
		assertThat(credential.getSource()).isEqualTo("test");
	}

	@ParameterizedTest
	@ValueSource(strings = { "my secret", "my+secret", "my + secret", "p@ss:w/rd" })
	void credentialsCanBeConfiguredWithSpecialCharactersInUsername(String username) {
		this.properties.setUsername(username);
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getUsername()).isEqualTo(username);
		MongoCredential credential = connectionString.getCredential();
		assertThat(credential).isNotNull();
		assertThat(credential.getUserName()).isEqualTo(username);
	}

	@ParameterizedTest
	@ValueSource(strings = { "my secret", "my+secret", "my + secret", "p@ss:w/rd" })
	void credentialsCanBeConfiguredWithSpecialCharactersInPassword(String password) {
		this.properties.setUsername("user");
		this.properties.setPassword(password.toCharArray());
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getPassword()).isEqualTo(password.toCharArray());
		MongoCredential credential = connectionString.getCredential();
		assertThat(credential).isNotNull();
		assertThat(credential.getPassword()).isEqualTo(password.toCharArray());
	}

	@Test
	void databaseCanBeConfigured() {
		this.properties.setDatabase("db");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getDatabase()).isEqualTo("db");
	}

	@ParameterizedTest
	@ValueSource(strings = { "my?db", "my%db", "my#db", "my+db", "my@db", "my:db", "my数据库" })
	void databaseCanBeConfiguredWithReservedCharacters(String database) {
		this.properties.setDatabase(database);
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getDatabase()).isEqualTo(database);
	}

	@Test
	void databaseHasDefaultWhenNotConfigured() {
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getDatabase()).isEqualTo("test");
		assertThat(connectionString.getConnectionString()).isEqualTo("mongodb://localhost/test");
	}

	@Test
	void protocolCanBeConfigured() {
		this.properties.setProtocol("mongodb+srv");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getConnectionString()).startsWith("mongodb+srv://");
	}

	@Test
	void authenticationDatabaseCanBeConfigured() {
		this.properties.setUsername("user");
		this.properties.setDatabase("db");
		this.properties.setAuthenticationDatabase("authdb");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getDatabase()).isEqualTo("db");
		assertThat(connectionString.getConnectionString()).isEqualTo("mongodb://user:@localhost/db?authSource=authdb");
		MongoCredential credential = connectionString.getCredential();
		assertThat(credential).isNotNull();
		assertThat(credential.getSource()).isEqualTo("authdb");
		assertThat(credential.getUserName()).isEqualTo("user");
	}

	@Test
	void authenticationDatabaseIsNotConfiguredWhenUsernameIsNotConfigured() {
		this.properties.setAuthenticationDatabase("authdb");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getCredential()).isNull();
	}

	@Test
	void replicaSetCanBeConfigured() {
		this.properties.setReplicaSetName("test");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getRequiredReplicaSetName()).isEqualTo("test");
	}

	@Test
	void replicaSetCanBeConfiguredWithDatabase() {
		this.properties.setUsername("user");
		this.properties.setDatabase("db");
		this.properties.setReplicaSetName("test");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getDatabase()).isEqualTo("db");
		assertThat(connectionString.getRequiredReplicaSetName()).isEqualTo("test");
	}

	@Test
	void replicaSetCanBeNull() {
		this.properties.setReplicaSetName(null);
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getRequiredReplicaSetName()).isNull();
		assertThat(connectionString.getConnectionString()).isEqualTo("mongodb://localhost/test");
	}

	@Test
	void replicaSetCanBeBlank() {
		this.properties.setReplicaSetName("");
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getRequiredReplicaSetName()).isNull();
		assertThat(connectionString.getConnectionString()).isEqualTo("mongodb://localhost/test");
	}

	@Test
	void whenAdditionalHostsAreConfiguredThenTheyAreIncludedInHostsOfConnectionString() {
		this.properties.setHost("mongo1.example.com");
		this.properties.setAdditionalHosts(List.of("mongo2.example.com", "mongo3.example.com"));
		ConnectionString connectionString = this.connectionDetails.getConnectionString();
		assertThat(connectionString.getHosts()).containsExactly("mongo1.example.com", "mongo2.example.com",
				"mongo3.example.com");
	}

	@Test
	void shouldReturnSslBundle() {
		SslBundle bundle1 = mock(SslBundle.class);
		this.sslBundleRegistry.registerBundle("bundle-1", bundle1);
		this.properties.getSsl().setBundle("bundle-1");
		SslBundle sslBundle = this.connectionDetails.getSslBundle();
		assertThat(sslBundle).isSameAs(bundle1);
	}

	@Test
	void shouldReturnSystemDefaultBundleIfSslIsEnabledButBundleNotSet() {
		this.properties.getSsl().setEnabled(true);
		SslBundle sslBundle = this.connectionDetails.getSslBundle();
		assertThat(sslBundle).isNotNull();
	}

	@Test
	void shouldReturnNullIfSslIsNotEnabled() {
		this.properties.getSsl().setEnabled(false);
		SslBundle sslBundle = this.connectionDetails.getSslBundle();
		assertThat(sslBundle).isNull();
	}

}
