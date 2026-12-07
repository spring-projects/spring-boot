/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.generic;

import java.util.HashMap;
import java.util.Map;

/**
 * A pojo with a complex generic signature.
 *
 * @param <T> the generic type
 * @author Stephane Nicoll
 */
public class UpperBoundGenericPojo<T extends Enum<T>> {

	private final Map<T, String> mappings = new HashMap<>();

	public Map<T, String> getMappings() {
		return this.mappings;
	}

}
