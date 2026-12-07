/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.cassandra;

import org.springframework.data.cassandra.repository.CassandraRepository;

interface SampleRepository extends CassandraRepository<SampleEntity, String> {

}
