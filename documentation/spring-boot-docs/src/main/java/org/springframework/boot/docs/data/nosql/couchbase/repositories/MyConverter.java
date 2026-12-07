/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.data.nosql.couchbase.repositories;

import org.springframework.core.convert.converter.Converter;

class MyConverter implements Converter<CouchbaseProperties, Boolean> {

	@Override
	public Boolean convert(CouchbaseProperties value) {
		return true;
	}

}
