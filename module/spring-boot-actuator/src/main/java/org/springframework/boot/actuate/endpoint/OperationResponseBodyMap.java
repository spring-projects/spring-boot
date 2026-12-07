/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.endpoint;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * {@link LinkedHashMap} to support {@link OperationResponseBody#of(java.util.Map)}.
 *
 * @param <K> the key type
 * @param <V> the value type
 * @author Phillip Webb
 */
class OperationResponseBodyMap<K, V> extends LinkedHashMap<K, V> implements OperationResponseBody {

	OperationResponseBodyMap(Map<? extends K, ? extends V> map) {
		super(map);
	}

}
