/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigureprocessor;

import java.io.OutputStream;

/**
 * Test configuration with an annotated method.
 *
 * @author Madhura Bhave
 */
public class TestMethodConfiguration {

	@TestConditionalOnClass(name = "java.io.InputStream", value = OutputStream.class)
	public Object method() {
		return null;
	}

}
