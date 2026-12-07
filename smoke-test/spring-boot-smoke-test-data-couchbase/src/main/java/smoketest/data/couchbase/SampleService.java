/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.couchbase;

import org.springframework.data.couchbase.core.CouchbaseTemplate;
import org.springframework.stereotype.Service;

@Service
public class SampleService {

	private final CouchbaseTemplate couchbaseTemplate;

	public SampleService(CouchbaseTemplate couchbaseTemplate) {
		this.couchbaseTemplate = couchbaseTemplate;
	}

	public SampleDocument findById(String id) {
		return this.couchbaseTemplate.findById(SampleDocument.class).one(id);
	}

}
