/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jetty.reactive;

import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.awaitility.Awaitility;
import org.eclipse.jetty.server.AbstractConnector;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.NetworkConnectionLimit;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import org.springframework.boot.jetty.JettyAccess;
import org.springframework.boot.jetty.JettyServerCustomizer;
import org.springframework.boot.jetty.JettyWebServer;
import org.springframework.boot.ssl.DefaultSslBundleRegistry;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.pem.PemSslStoreBundle;
import org.springframework.boot.ssl.pem.PemSslStoreDetails;
import org.springframework.boot.testsupport.classpath.resources.WithPackageResources;
import org.springframework.boot.web.server.Shutdown;
import org.springframework.boot.web.server.Ssl;
import org.springframework.boot.web.server.Ssl.ServerNameSslBundle;
import org.springframework.boot.web.server.reactive.AbstractReactiveWebServerFactoryTests;
import org.springframework.boot.web.server.reactive.ConfigurableReactiveWebServerFactory;
import org.springframework.http.server.reactive.HttpHandler;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link JettyReactiveWebServerFactory} and {@link JettyWebServer}.
 *
 * @author Brian Clozel
 * @author Madhura Bhave
 * @author Moritz Halbritter
 * @author WooSeung Kim
 * @author Armen Petrosyan
 */
class JettyReactiveWebServerFactoryTests extends AbstractReactiveWebServerFactoryTests {

	@Override
	protected JettyReactiveWebServerFactory getFactory() {
		return new JettyReactiveWebServerFactory(0);
	}

	@Test
	@Override
	@Disabled("Jetty 12 does not support User-Agent-based compression")
	// TODO Is this true with Jetty 12?
	protected void noCompressionForUserAgent() {

	}

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void setNullServerCustomizersShouldThrowException() {
		JettyReactiveWebServerFactory factory = getFactory();
		assertThatIllegalArgumentException().isThrownBy(() -> factory.setServerCustomizers(null))
			.withMessageContaining("'customizers' must not be null");
	}

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void addNullServerCustomizersShouldThrowException() {
		JettyReactiveWebServerFactory factory = getFactory();
		assertThatIllegalArgumentException()
			.isThrownBy(() -> factory.addServerCustomizers((JettyServerCustomizer[]) null))
			.withMessageContaining("'customizers' must not be null");
	}

	@Test
	void jettyCustomizersShouldBeInvoked() {
		HttpHandler handler = mock(HttpHandler.class);
		JettyReactiveWebServerFactory factory = getFactory();
		JettyServerCustomizer[] configurations = new JettyServerCustomizer[4];
		Arrays.setAll(configurations, (i) -> mock(JettyServerCustomizer.class));
		factory.setServerCustomizers(Arrays.asList(configurations[0], configurations[1]));
		factory.addServerCustomizers(configurations[2], configurations[3]);
		this.webServer = factory.getWebServer(handler);
		InOrder ordered = inOrder((Object[]) configurations);
		for (JettyServerCustomizer configuration : configurations) {
			ordered.verify(configuration).customize(any(Server.class));
		}
	}

	@Test
	void specificIPAddressNotReverseResolved() throws Exception {
		JettyReactiveWebServerFactory factory = getFactory();
		InetAddress localhost = InetAddress.getLocalHost();
		factory.setAddress(InetAddress.getByAddress(localhost.getAddress()));
		this.webServer = factory.getWebServer(mock(HttpHandler.class));
		this.webServer.start();
		Connector connector = ((JettyWebServer) this.webServer).getServer().getConnectors()[0];
		assertThat(((ServerConnector) connector).getHost()).isEqualTo(localhost.getHostAddress());
	}

	@Test
	@SuppressWarnings("removal")
	void deprecatedUseForwardedHeaders() {
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setUseForwardHeaders(true);
		assertThat(getForwardedHeaderEchoResponse(factory, "X-Forwarded-Proto", "https")).isEqualTo("https");
	}

	@Test
	@SuppressWarnings("removal")
	void deprecatedUseForwardedHeadersWhenFalse() {
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setUseForwardHeaders(true);
		assertThat(factory.isUseForwardHeaders()).isTrue();
		factory.setUseForwardHeaders(false);
		assertThat(factory.isUseForwardHeaders()).isFalse();
		assertThat(factory.getForwardedRequestHeaders()).isNull();
		assertThat(getForwardedHeaderEchoResponse(factory, "X-Forwarded-Proto", "https")).isEqualTo("http");
	}

	@Test
	@Override
	protected void forwardedRequestHeadersWhenXForwardedNamingWithPrefix() {
		assertThatIllegalStateException()
			.isThrownBy(() -> super.forwardedRequestHeadersWhenXForwardedNamingWithPrefix())
			.withMessage("Jetty does not support the 'prefix' forwarded header");
	}

	@Test
	void whenServerIsShuttingDownGracefullyThenNewConnectionsCannotBeMade() {
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setShutdown(Shutdown.GRACEFUL);
		BlockingHandler blockingHandler = new BlockingHandler();
		this.webServer = factory.getWebServer(blockingHandler);
		this.webServer.start();
		WebClient webClient = getWebClient(this.webServer.getPort()).build();
		this.webServer.shutDownGracefully((result) -> {
		});
		Awaitility.await().atMost(Duration.ofSeconds(30)).until(() -> {
			blockingHandler.stopBlocking();
			try {
				webClient.get().retrieve().toBodilessEntity().block();
				return false;
			}
			catch (RuntimeException ex) {
				return ex.getCause() instanceof ConnectException;
			}
		});
		this.webServer.stop();
	}

	@Test
	void shouldApplyMaxConnections() {
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setMaxConnections(1);
		this.webServer = factory.getWebServer(new EchoHandler());
		Server server = ((JettyWebServer) this.webServer).getServer();
		NetworkConnectionLimit connectionLimit = server.getBean(NetworkConnectionLimit.class);
		assertThat(connectionLimit).isNotNull();
		assertThat(connectionLimit.getMaxNetworkConnectionCount()).isOne();
	}

	@Test
	void shouldLimitConnectionsWhenMaxConnectionsIsSet() throws Exception {
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setMaxConnections(1);
		this.webServer = factory.getWebServer(new EchoHandler());
		this.webServer.start();
		assertThatConnectionLimitApplies();
	}

	@Test
	void shouldLimitConnectionsWhenMaxConnectionsIsSetAndSslIsEnabled() throws Exception {
		Ssl ssl = new Ssl();
		ssl.setKeyStore("classpath:org/springframework/boot/jetty/test.jks");
		ssl.setKeyStorePassword("secret");
		ssl.setKeyPassword("password");
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setSsl(ssl);
		factory.setMaxConnections(1);
		this.webServer = factory.getWebServer(new EchoHandler());
		this.webServer.start();
		assertThatConnectionLimitApplies();
	}

	private void assertThatConnectionLimitApplies() throws Exception {
		Server server = ((JettyWebServer) this.webServer).getServer();
		NetworkConnectionLimit connectionLimit = server.getBean(NetworkConnectionLimit.class);
		AbstractConnector connector = (AbstractConnector) server.getConnectors()[0];
		assertThat(connector.getBeans(NetworkConnectionLimit.class)).contains(connectionLimit);
		try (Socket socket = new Socket("127.0.0.1", this.webServer.getPort())) {
			Awaitility.await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
				assertThat(connectionLimit.getNetworkConnectionCount()).isOne();
				assertThat(connector.isAccepting()).isFalse();
			});
		}
	}

	@Test
	void sslServerNameBundlesConfigurationThrowsException() {
		Ssl ssl = new Ssl();
		ssl.setBundle("test");
		List<ServerNameSslBundle> bundles = List.of(new ServerNameSslBundle("first", "test1"),
				new ServerNameSslBundle("second", "test2"));
		ssl.setServerNameBundles(bundles);
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setSsl(ssl);
		assertThatIllegalStateException().isThrownBy(() -> this.webServer = factory.getWebServer(new EchoHandler()))
			.withMessageContaining("Server name SSL bundles are not supported with Jetty");
	}

	@Test
	@WithPackageResources({ "1.key", "1.crt", "2.key", "2.crt" })
	void shouldUpdateSslWhenReloadingSslBundles() throws Exception {
		DefaultSslBundleRegistry bundles = new DefaultSslBundleRegistry("test", createSslBundle("1.key", "1.crt"));
		JettyReactiveWebServerFactory factory = getFactory();
		factory.setSslBundles(bundles);
		factory.setSsl(Ssl.forBundle("test"));
		this.webServer = factory.getWebServer(new EchoHandler());
		this.webServer.start();
		assertThat(getPeerPrincipal()).isEqualTo("CN=1");
		bundles.updateBundle("test", createSslBundle("2.key", "2.crt"));
		assertThat(getPeerPrincipal()).isEqualTo("CN=2");
	}

	@Override
	protected String startedLogMessage() {
		return JettyAccess.getStartedLogMessage((JettyWebServer) this.webServer);
	}

	@Override
	protected void addConnector(int port, ConfigurableReactiveWebServerFactory factory) {
		((JettyReactiveWebServerFactory) factory).addServerCustomizers((server) -> {
			ServerConnector connector = new ServerConnector(server);
			connector.setPort(port);
			server.addConnector(connector);
		});
	}

	private String getPeerPrincipal() throws Exception {
		SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, (chain, authType) -> true).build();
		try (SSLSocket socket = (SSLSocket) sslContext.getSocketFactory()
			.createSocket("localhost", this.webServer.getPort())) {
			socket.startHandshake();
			return socket.getSession().getPeerPrincipal().getName();
		}
	}

	private static SslBundle createSslBundle(String key, String certificate) {
		return SslBundle.of(new PemSslStoreBundle(
				new PemSslStoreDetails(null, "classpath:" + certificate, "classpath:" + key), null));
	}

}
