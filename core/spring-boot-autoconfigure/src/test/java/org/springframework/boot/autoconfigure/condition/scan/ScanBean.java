/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.condition.scan;

public class ScanBean {

	private final String value;

	public ScanBean(String value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return this.value;
	}

}
