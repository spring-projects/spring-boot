/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.data.nosql.couchbase.repositories

import org.springframework.core.convert.converter.Converter

internal class MyConverter : Converter<CouchbaseProperties, Boolean> {

	override fun convert(value: CouchbaseProperties): Boolean {
		return true
	}

}

