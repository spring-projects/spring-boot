/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.test.autoconfigure.server;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Test response.
 *
 * @author Daniil Razorenov
 */
@XmlRootElement(name = "response")
class Response {

	@XmlElement(required = true)
	private int code;

	Response(int code) {
		this.code = code;
	}

	Response() {
	}

}
