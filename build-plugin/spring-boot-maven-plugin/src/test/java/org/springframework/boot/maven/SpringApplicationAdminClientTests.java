/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.maven;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.SocketTimeoutException;
import java.rmi.ConnectIOException;
import java.rmi.NoSuchObjectException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;

import javax.naming.CommunicationException;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;

/**
 * Tests for {@link SpringApplicationAdminClient}.
 *
 * @author Ben Hinssen
 */
class SpringApplicationAdminClientTests {

	@Test
	void isMBeanServerNotUpYetWhenConnectionRefusedReturnsTrue() throws IOException {
		int port = findUnusedPort();
		assertThatIOException().isThrownBy(() -> SpringApplicationAdminClient.connect(port, "secret"))
			.satisfies((ex) -> assertThat(SpringApplicationAdminClient.isMBeanServerNotUpYet(ex)).isTrue());
	}

	@Test
	void isMBeanServerNotUpYetWhenRegistryHasNoJmxrmiBindingReturnsTrue() throws IOException {
		PortCapturingServerSocketFactory serverSocketFactory = new PortCapturingServerSocketFactory();
		Registry registry = LocateRegistry.createRegistry(0, null, serverSocketFactory);
		try {
			assertThatIOException()
				.isThrownBy(() -> SpringApplicationAdminClient.connect(serverSocketFactory.getPort(), "secret"))
				.satisfies((ex) -> assertThat(SpringApplicationAdminClient.isMBeanServerNotUpYet(ex)).isTrue());
		}
		finally {
			UnicastRemoteObject.unexportObject(registry, true);
		}
	}

	@Test
	void isMBeanServerNotUpYetWhenRegistryIsNotExportedReturnsTrue() {
		CommunicationException namingException = new CommunicationException();
		namingException.setRootCause(new NoSuchObjectException("no such object in table"));
		IOException ex = new IOException("Failed to retrieve RMIServer stub: " + namingException, namingException);
		assertThat(SpringApplicationAdminClient.isMBeanServerNotUpYet(ex)).isTrue();
	}

	@Test
	void isMBeanServerNotUpYetWhenPortUsedByNonRmiProcessReturnsFalse() {
		CommunicationException namingException = new CommunicationException();
		namingException.setRootCause(new ConnectIOException("error during JRMP connection establishment",
				new SocketTimeoutException("Read timed out")));
		IOException ex = new IOException("Failed to retrieve RMIServer stub: " + namingException, namingException);
		assertThat(SpringApplicationAdminClient.isMBeanServerNotUpYet(ex)).isFalse();
	}

	private static int findUnusedPort() throws IOException {
		try (ServerSocket socket = new ServerSocket(0)) {
			return socket.getLocalPort();
		}
	}

	static class PortCapturingServerSocketFactory implements RMIServerSocketFactory {

		private volatile int port;

		@Override
		public ServerSocket createServerSocket(int port) throws IOException {
			ServerSocket serverSocket = new ServerSocket(port);
			this.port = serverSocket.getLocalPort();
			return serverSocket;
		}

		int getPort() {
			return this.port;
		}

	}

}
