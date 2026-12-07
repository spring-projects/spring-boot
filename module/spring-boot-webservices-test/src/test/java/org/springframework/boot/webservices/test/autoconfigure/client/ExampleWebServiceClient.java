/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.test.autoconfigure.client;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.webservices.client.WebServiceTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.ws.client.core.WebServiceTemplate;

/**
 * Example web client used with {@link WebServiceClientTest @WebServiceClientTest} tests.
 *
 * @author Dmytro Nosan
 */
@Service
public class ExampleWebServiceClient {

	private final WebServiceTemplate webServiceTemplate;

	public ExampleWebServiceClient(WebServiceTemplateBuilder builder) {
		this.webServiceTemplate = builder.build();
	}

	public @Nullable Response test() {
		return (Response) this.webServiceTemplate.marshalSendAndReceive("https://example.com", new Request());
	}

}
