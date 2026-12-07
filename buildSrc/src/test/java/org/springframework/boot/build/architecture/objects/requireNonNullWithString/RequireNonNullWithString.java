/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.objects.requireNonNullWithString;

import java.util.Objects;

class RequireNonNullWithString {

	void exampleMethod() {
		Objects.requireNonNull(new Object(), "Object cannot be null");
	}

}
