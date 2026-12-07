/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.cassandra;

import org.springframework.data.cassandra.core.CassandraTemplate;
import org.springframework.stereotype.Service;

@Service
public class SampleService {

	private final CassandraTemplate cassandraTemplate;

	public SampleService(CassandraTemplate cassandraTemplate) {
		this.cassandraTemplate = cassandraTemplate;
	}

	public boolean hasRecord(SampleEntity entity) {
		String id = entity.getId();
		if (id == null) {
			return false;
		}
		return this.cassandraTemplate.exists(id, SampleEntity.class);
	}

}
