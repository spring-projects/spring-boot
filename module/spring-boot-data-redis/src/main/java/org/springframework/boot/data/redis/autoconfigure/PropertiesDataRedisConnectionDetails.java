/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.redis.autoconfigure;

import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Adapts {@link DataRedisProperties} to {@link DataRedisConnectionDetails}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Scott Frederick
 * @author Yanming Zhou
 * @author Phillip Webb
 */
class PropertiesDataRedisConnectionDetails implements DataRedisConnectionDetails {

	private final DataRedisProperties properties;

	private final @Nullable SslBundles sslBundles;

	PropertiesDataRedisConnectionDetails(DataRedisProperties properties, @Nullable SslBundles sslBundles) {
		this.properties = properties;
		this.sslBundles = sslBundles;
	}

	@Override
	public @Nullable String getUsername() {
		DataRedisUrl redisUrl = getRedisUrl();
		return (redisUrl != null) ? redisUrl.credentials().username() : this.properties.getUsername();
	}

	@Override
	public @Nullable String getPassword() {
		DataRedisUrl redisUrl = getRedisUrl();
		return (redisUrl != null) ? redisUrl.credentials().password() : this.properties.getPassword();
	}

	@Override
	public @Nullable SslBundle getSslBundle() {
		if (!this.properties.getSsl().isEnabled()) {
			return null;
		}
		String bundleName = this.properties.getSsl().getBundle();
		if (StringUtils.hasLength(bundleName)) {
			Assert.notNull(this.sslBundles, "SSL bundle name has been set but no SSL bundles found in context");
			return this.sslBundles.getBundle(bundleName);
		}
		return SslBundle.systemDefault();
	}

	@Override
	public Standalone getStandalone() {
		DataRedisUrl redisUrl = getRedisUrl();
		return (redisUrl != null)
				? Standalone.of(redisUrl.uri().getHost(), redisUrl.uri().getPort(), redisUrl.database())
				: Standalone.of(this.properties.getHost(), this.properties.getPort(), this.properties.getDatabase());
	}

	@Override
	public @Nullable Sentinel getSentinel() {
		DataRedisProperties.Sentinel sentinel = this.properties.getSentinel();
		return (sentinel != null) ? new PropertiesSentinel(getStandalone().getDatabase(), sentinel) : null;
	}

	@Override
	public @Nullable Cluster getCluster() {
		DataRedisProperties.Cluster cluster = this.properties.getCluster();
		return (cluster != null) ? new PropertiesCluster(cluster) : null;
	}

	@Override
	public @Nullable MasterReplica getMasterReplica() {
		DataRedisProperties.Masterreplica masterreplica = this.properties.getMasterreplica();
		return (masterreplica != null) ? new PropertiesMasterReplica(getStandalone().getDatabase(), masterreplica)
				: null;
	}

	private @Nullable DataRedisUrl getRedisUrl() {
		return DataRedisUrl.of(this.properties.getUrl());
	}

	private static List<Node> asNodes(@Nullable List<String> nodes) {
		if (nodes == null) {
			return Collections.emptyList();
		}
		return nodes.stream().map(PropertiesDataRedisConnectionDetails::asNode).toList();
	}

	private static Node asNode(String node) {
		int portSeparatorIndex = node.lastIndexOf(':');
		String host = node.substring(0, portSeparatorIndex);
		int port = Integer.parseInt(node.substring(portSeparatorIndex + 1));
		return new Node(host, port);
	}

	/**
	 * {@link Cluster} implementation backed by properties.
	 */
	private static class PropertiesCluster implements Cluster {

		private final List<Node> nodes;

		PropertiesCluster(DataRedisProperties.Cluster properties) {
			this.nodes = asNodes(properties.getNodes());
		}

		@Override
		public List<Node> getNodes() {
			return this.nodes;
		}

	}

	/**
	 * {@link MasterReplica} implementation backed by properties.
	 */
	private static class PropertiesMasterReplica implements MasterReplica {

		private final int database;

		private final List<Node> nodes;

		PropertiesMasterReplica(int database, DataRedisProperties.Masterreplica properties) {
			this.database = database;
			this.nodes = asNodes(properties.getNodes());
		}

		@Override
		public int getDatabase() {
			return this.database;
		}

		@Override
		public List<Node> getNodes() {
			return this.nodes;
		}

	}

	/**
	 * {@link Sentinel} implementation backed by properties.
	 */
	private static class PropertiesSentinel implements Sentinel {

		private final int database;

		private final DataRedisProperties.Sentinel properties;

		PropertiesSentinel(int database, DataRedisProperties.Sentinel properties) {
			this.database = database;
			this.properties = properties;
		}

		@Override
		public int getDatabase() {
			return this.database;
		}

		@Override
		public String getMaster() {
			String master = this.properties.getMaster();
			Assert.state(master != null, "'master' must not be null");
			return master;
		}

		@Override
		public List<Node> getNodes() {
			return asNodes(this.properties.getNodes());
		}

		@Override
		public @Nullable String getUsername() {
			return this.properties.getUsername();
		}

		@Override
		public @Nullable String getPassword() {
			return this.properties.getPassword();
		}

	}

}
