/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.autoconfigure.data.cassandra;

import org.springframework.boot.data.cassandra.test.autoconfigure.DataCassandraTest;
import org.springframework.data.cassandra.repository.CassandraRepository;

/**
 * Example repository used with {@link DataCassandraTest @DataCassandraTest} tests.
 *
 * @author Artsiom Yudovin
 */
interface ExampleRepository extends CassandraRepository<ExampleEntity, String> {

}
