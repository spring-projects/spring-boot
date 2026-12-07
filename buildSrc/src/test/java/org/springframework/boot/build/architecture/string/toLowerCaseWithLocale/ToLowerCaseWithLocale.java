/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.string.toLowerCaseWithLocale;

import java.util.Locale;

class ToLowerCaseWithLocale {

	void exampleMethod() {
		String test = "Object must not be null";
		System.out.println(test.toLowerCase(Locale.ENGLISH));
	}

}
