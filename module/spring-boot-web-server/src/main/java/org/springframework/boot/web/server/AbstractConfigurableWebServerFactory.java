/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.web.error.ErrorPage;
import org.springframework.boot.web.server.Ssl.ServerNameSslBundle;
import org.springframework.util.Assert;
import org.springframework.util.FileSystemUtils;

/**
 * Abstract base class for {@link ConfigurableWebServerFactory} implementations.
 *
 * @author Phillip Webb
 * @author Dave Syer
 * @author Andy Wilkinson
 * @author Stephane Nicoll
 * @author Ivan Sopov
 * @author Eddú Meléndez
 * @author Brian Clozel
 * @author Scott Frederick
 * @since 2.0.0
 */
public abstract class AbstractConfigurableWebServerFactory implements ConfigurableWebServerFactory {

	private int port = 8080;

	private @Nullable InetAddress address;

	private Set<ErrorPage> errorPages = new LinkedHashSet<>();

	private @Nullable Ssl ssl;

	private @Nullable SslBundles sslBundles;

	private @Nullable Http2 http2;

	private @Nullable Compression compression;

	private @Nullable String serverHeader;

	private @Nullable ForwardedRequestHeaders forwardedRequestHeaders;

	private Shutdown shutdown = Shutdown.IMMEDIATE;

	/**
	 * Create a new {@link AbstractConfigurableWebServerFactory} instance.
	 */
	public AbstractConfigurableWebServerFactory() {
	}

	/**
	 * Create a new {@link AbstractConfigurableWebServerFactory} instance with the
	 * specified port.
	 * @param port the port number for the web server
	 */
	public AbstractConfigurableWebServerFactory(int port) {
		this.port = port;
	}

	/**
	 * The port that the web server listens on.
	 * @return the port
	 */
	public int getPort() {
		return this.port;
	}

	@Override
	public void setPort(int port) {
		this.port = port;
	}

	/**
	 * Return the address that the web server binds to.
	 * @return the address
	 */
	public @Nullable InetAddress getAddress() {
		return this.address;
	}

	@Override
	public void setAddress(@Nullable InetAddress address) {
		this.address = address;
	}

	/**
	 * Returns a mutable set of {@link ErrorPage ErrorPages} that will be used when
	 * handling exceptions.
	 * @return the error pages
	 */
	public Set<ErrorPage> getErrorPages() {
		return this.errorPages;
	}

	@Override
	public void setErrorPages(Set<? extends ErrorPage> errorPages) {
		Assert.notNull(errorPages, "'errorPages' must not be null");
		this.errorPages = new LinkedHashSet<>(errorPages);
	}

	@Override
	public void addErrorPages(ErrorPage... errorPages) {
		Assert.notNull(errorPages, "'errorPages' must not be null");
		this.errorPages.addAll(Arrays.asList(errorPages));
	}

	public @Nullable Ssl getSsl() {
		return this.ssl;
	}

	@Override
	public void setSsl(@Nullable Ssl ssl) {
		this.ssl = ssl;
	}

	/**
	 * Return the configured {@link SslBundles}.
	 * @return the {@link SslBundles} or {@code null}
	 * @since 3.2.0
	 */
	public @Nullable SslBundles getSslBundles() {
		return this.sslBundles;
	}

	@Override
	public void setSslBundles(@Nullable SslBundles sslBundles) {
		this.sslBundles = sslBundles;
	}

	public @Nullable Http2 getHttp2() {
		return this.http2;
	}

	@Override
	public void setHttp2(@Nullable Http2 http2) {
		this.http2 = http2;
	}

	public @Nullable Compression getCompression() {
		return this.compression;
	}

	@Override
	public void setCompression(@Nullable Compression compression) {
		this.compression = compression;
	}

	public @Nullable String getServerHeader() {
		return this.serverHeader;
	}

	@Override
	public void setServerHeader(@Nullable String serverHeader) {
		this.serverHeader = serverHeader;
	}

	public @Nullable ForwardedRequestHeaders getForwardedRequestHeaders() {
		return this.forwardedRequestHeaders;
	}

	@Override
	public void setForwardedRequestHeaders(@Nullable ForwardedRequestHeaders forwardedRequestHeaders) {
		this.forwardedRequestHeaders = forwardedRequestHeaders;
	}

	@Override
	public void setShutdown(Shutdown shutdown) {
		this.shutdown = shutdown;
	}

	/**
	 * Returns the shutdown configuration that will be applied to the server.
	 * @return the shutdown configuration
	 * @since 2.3.0
	 */
	public Shutdown getShutdown() {
		return this.shutdown;
	}

	/**
	 * Return the {@link SslBundle} that should be used with this server.
	 * @return the SSL bundle
	 */
	protected final SslBundle getSslBundle() {
		return WebServerSslBundle.get(this.ssl, this.sslBundles);
	}

	protected final Map<String, SslBundle> getServerNameSslBundles() {
		Assert.state(this.ssl != null, "'ssl' must not be null");
		return this.ssl.getServerNameBundles()
			.stream()
			.collect(Collectors.toMap(ServerNameSslBundle::serverName, (serverNameSslBundle) -> {
				Assert.state(this.sslBundles != null, "'sslBundles' must not be null");
				return this.sslBundles.getBundle(serverNameSslBundle.bundle());
			}));
	}

	/**
	 * Return the absolute temp dir for given web server.
	 * @param prefix server name
	 * @return the temp dir for given server.
	 * @deprecated since 4.1.0 for removal in 4.3.0 in favor of {@link TempDirs}.
	 */
	@Deprecated(since = "4.1.0", forRemoval = true)
	protected final File createTempDir(String prefix) {
		try {
			File tempDir = Files.createTempDirectory(prefix + "." + getPort() + ".").toFile();
			tempDir.deleteOnExit();
			return tempDir;
		}
		catch (IOException ex) {
			throw new WebServerException(
					"Unable to create tempDir. java.io.tmpdir is set to " + System.getProperty("java.io.tmpdir"), ex);
		}
	}

	/**
	 * Manages temporary directories.
	 *
	 * @since 4.1.0
	 */
	public static class TempDirs {

		private final Set<Path> dirs = new HashSet<>();

		private final int port;

		public TempDirs(int port) {
			this.port = port;
		}

		/**
		 * Creates a temporary directory and registers it for {@link #cleanup cleanup}.
		 * @param prefix the directory prefix
		 * @return the path to the temporary directory
		 */
		public Path createTempDir(String prefix) {
			try {
				Path directory = Files.createTempDirectory(prefix + "." + this.port + ".").toAbsolutePath();
				this.dirs.add(directory);
				return directory;
			}
			catch (IOException ex) {
				throw new WebServerException(
						"Unable to create tempDir. java.io.tmpdir is set to " + System.getProperty("java.io.tmpdir"),
						ex);
			}
		}

		/**
		 * Deletes all created temporary directories.
		 */
		public void cleanup() {
			for (Path dir : this.dirs) {
				try {
					FileSystemUtils.deleteRecursively(dir);
				}
				catch (IOException ex) {
					// Ignore
				}
			}
			this.dirs.clear();
		}

	}

}
