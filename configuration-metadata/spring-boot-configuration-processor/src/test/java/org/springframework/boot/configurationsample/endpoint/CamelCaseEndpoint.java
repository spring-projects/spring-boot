/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.endpoint;

import org.springframework.boot.configurationsample.TestEndpoint;

/**
 * An endpoint with an upper camel case id.
 *
 * @author Stephane Nicoll
 */
@TestEndpoint(id = "PascalCase")
public class CamelCaseEndpoint {

}
