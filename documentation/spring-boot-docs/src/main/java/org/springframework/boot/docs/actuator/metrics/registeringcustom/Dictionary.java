/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.actuator.metrics.registeringcustom;

import java.util.Collections;
import java.util.List;

class Dictionary {

	static Dictionary load() {
		return new Dictionary();
	}

	List<String> getWords() {
		return Collections.emptyList();
	}

}
