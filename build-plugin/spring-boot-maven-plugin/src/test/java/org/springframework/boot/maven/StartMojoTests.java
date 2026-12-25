/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.maven;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;

import org.apache.maven.toolchain.ToolchainManager;
import org.junit.jupiter.api.Test;

import org.springframework.boot.maven.StartMojo.CreateJmxConnector;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link StartMojo}.
 *
 * @author Ben Hinssen
 */
class StartMojoTests {

	private final StartMojo mojo = new StartMojo(mock(ToolchainManager.class));

	@Test
	void createJmxConnectorWhenNothingListensOnPortReturnsNull() throws Exception {
		int port = findUnusedPort();
		assertThat(createJmxConnector(port).call()).isNull();
	}

	@Test
	void createJmxConnectorWhenRegistryIsNotExportedYetReturnsNull() throws Exception {
		PortCapturingServerSocketFactory serverSocketFactory = new PortCapturingServerSocketFactory();
		Remote remote = new Remote() {
		};
		UnicastRemoteObject.exportObject(remote, 0, null, serverSocketFactory);
		try {
			assertThat(createJmxConnector(serverSocketFactory.getPort()).call()).isNull();
		}
		finally {
			UnicastRemoteObject.unexportObject(remote, true);
		}
	}

	@Test
	void createJmxConnectorWhenRegistryHasNoJmxrmiBindingReturnsNull() throws Exception {
		PortCapturingServerSocketFactory serverSocketFactory = new PortCapturingServerSocketFactory();
		Registry registry = LocateRegistry.createRegistry(0, null, serverSocketFactory);
		try {
			assertThat(createJmxConnector(serverSocketFactory.getPort()).call()).isNull();
		}
		finally {
			UnicastRemoteObject.unexportObject(registry, true);
		}
	}

	@Test
	void createJmxConnectorWhenPortIsUsedByNonRmiProcessThrowsException() throws Exception {
		try (ServerSocket serverSocket = new ServerSocket(0)) {
			Thread thread = new Thread(() -> respondWithHttp(serverSocket));
			thread.setDaemon(true);
			thread.start();
			assertThatIOException().isThrownBy(() -> createJmxConnector(serverSocket.getLocalPort()).call());
		}
	}

	private CreateJmxConnector createJmxConnector(int port) {
		return this.mojo.new CreateJmxConnector(port, "secret");
	}

	private static void respondWithHttp(ServerSocket serverSocket) {
		while (!serverSocket.isClosed()) {
			try (Socket socket = serverSocket.accept()) {
				OutputStream outputStream = socket.getOutputStream();
				outputStream.write("HTTP/1.1 400 Bad Request\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
				outputStream.flush();
				InputStream inputStream = socket.getInputStream();
				while (inputStream.read() != -1) {
					// Wait for the client to close the connection
				}
			}
			catch (IOException ex) {
				// Server socket closed
			}
		}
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
