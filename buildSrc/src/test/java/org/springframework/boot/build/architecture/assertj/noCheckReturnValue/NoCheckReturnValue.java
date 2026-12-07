/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.assertj.noCheckReturnValue;

import org.assertj.core.api.AbstractAssert;

public class NoCheckReturnValue extends AbstractAssert<NoCheckReturnValue, Object> {

	NoCheckReturnValue() {
		super(null, NoCheckReturnValue.class);
	}

	public Object notReturningSelf() {
		return new Object();
	}

}
