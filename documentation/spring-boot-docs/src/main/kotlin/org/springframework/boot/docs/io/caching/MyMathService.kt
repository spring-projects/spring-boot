/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.caching

import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Component

@Suppress("UNUSED_PARAMETER")
@Component
class MyMathService {

	@Cacheable("piDecimals")
	fun computePiDecimal(precision: Int): Int {
		/**/ return 0
	}

}

