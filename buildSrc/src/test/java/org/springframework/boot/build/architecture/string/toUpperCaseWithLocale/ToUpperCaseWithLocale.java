/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.string.toUpperCaseWithLocale;

import java.util.Locale;

class ToUpperCaseWithLocale {

	void exampleMethod() {
		String test = "Object must not be null";
		System.out.println(test.toUpperCase(Locale.ROOT));
	}

}
