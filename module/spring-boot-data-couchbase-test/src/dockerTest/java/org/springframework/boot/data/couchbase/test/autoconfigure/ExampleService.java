/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.couchbase.test.autoconfigure;

import org.springframework.data.couchbase.core.CouchbaseTemplate;
import org.springframework.stereotype.Service;

/**
 * Example service used with {@link DataCouchbaseTest @DataCouchbaseTest} tests.
 *
 * @author Eddú Meléndez
 */
@Service
public class ExampleService {

	private final CouchbaseTemplate couchbaseTemplate;

	public ExampleService(CouchbaseTemplate couchbaseTemplate) {
		this.couchbaseTemplate = couchbaseTemplate;
	}

	public ExampleDocument findById(String id) {
		return this.couchbaseTemplate.findById(ExampleDocument.class).one(id);
	}

}
