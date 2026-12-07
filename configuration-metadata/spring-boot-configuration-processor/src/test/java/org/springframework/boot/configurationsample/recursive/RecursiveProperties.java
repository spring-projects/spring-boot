/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.recursive;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

@TestConfigurationProperties("prefix")
public class RecursiveProperties {

	private RecursiveProperties recursive;

	public RecursiveProperties getRecursive() {
		return this.recursive;
	}

	public void setRecursive(RecursiveProperties recursive) {
		this.recursive = recursive;
	}

}
