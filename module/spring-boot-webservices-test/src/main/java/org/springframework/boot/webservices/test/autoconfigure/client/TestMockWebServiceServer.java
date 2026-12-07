/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.test.autoconfigure.client;

import org.springframework.ws.test.client.MockWebServiceMessageSender;
import org.springframework.ws.test.client.MockWebServiceServer;

/**
 * Test {@link MockWebServiceServer} which provides access to the underlying
 * {@link MockWebServiceMessageSender}.
 *
 * @author Dmytro Nosan
 */
final class TestMockWebServiceServer extends MockWebServiceServer {

	private final MockWebServiceMessageSender mockMessageSender;

	TestMockWebServiceServer(MockWebServiceMessageSender mockMessageSender) {
		super(mockMessageSender);
		this.mockMessageSender = mockMessageSender;
	}

	MockWebServiceMessageSender getMockMessageSender() {
		return this.mockMessageSender;
	}

}
