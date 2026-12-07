/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webservices.test.autoconfigure.client;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Test response.
 *
 * @author Dmytro Nosan
 */
@XmlRootElement(name = "response")
@XmlAccessorType(XmlAccessType.FIELD)
class Response {

	private int status;

	int getStatus() {
		return this.status;
	}

}
