/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.junit.enumsource.valuenecessary;

import org.junit.jupiter.params.provider.EnumSource;

class EnumSourceValueNecessary {

	@EnumSource(Example.class)
	void exampleMethod(String thing, Example example) {

	}

	enum Example {

		ONE, TWO, THREE

	}

}
