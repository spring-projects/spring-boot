/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.collectors.toList;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

class CollectorsToList {

	void exampleMethod() {
		List<String> strings = Stream.of("a", "b", "c").collect(Collectors.toList());
	}

}
