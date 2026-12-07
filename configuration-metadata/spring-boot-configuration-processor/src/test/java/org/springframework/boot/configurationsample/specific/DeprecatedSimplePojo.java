/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.specific;

/**
 * POJO for use with samples needing a deprecated value.
 *
 * @author Jared Bates
 */
public class DeprecatedSimplePojo {

	private int value;

	@Deprecated
	public int getValue() {
		return this.value;
	}

	public void setValue(int value) {
		this.value = value;
	}

}
