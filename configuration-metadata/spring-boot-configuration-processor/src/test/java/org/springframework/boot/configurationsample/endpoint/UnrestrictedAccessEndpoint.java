/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.endpoint;

import org.springframework.boot.configurationsample.TestEndpoint;

/**
 * An endpoint with unrestricted access unless configured explicitly.
 *
 * @author Andy Wilkinson
 */
@TestEndpoint(id = "unrestrictedaccess")
public class UnrestrictedAccessEndpoint {

}
