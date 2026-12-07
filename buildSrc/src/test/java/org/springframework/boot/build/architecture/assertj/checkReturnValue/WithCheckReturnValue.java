/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.assertj.checkReturnValue;

import org.assertj.core.api.AbstractAssert;

import org.springframework.lang.CheckReturnValue;

public class WithCheckReturnValue extends AbstractAssert<WithCheckReturnValue, Object> {

	WithCheckReturnValue() {
		super(null, WithCheckReturnValue.class);
	}

	@CheckReturnValue
	public Object notReturningSelf() {
		return new Object();
	}

	@Override
	public WithCheckReturnValue isEqualTo(Object expected) {
		return super.isEqualTo(expected);
	}

}
