/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.specific;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.simple.SimpleProperties;

/**
 * Properties that conflict with {@link SimpleProperties}.
 *
 * @author Stephane Nicoll
 */
@TestConfigurationProperties("simple")
public class SimpleConflictingProperties {

	private String flag = "hello";

	public String getFlag() {
		return this.flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

}
