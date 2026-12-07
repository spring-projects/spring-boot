/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jdbc.test.autoconfigure;

import org.springframework.data.repository.CrudRepository;

/**
 * Example repository used with {@link DataJdbcTest @DataJdbcTest} tests.
 *
 * @author Andy Wilkinson
 */
interface ExampleRepository extends CrudRepository<ExampleEntity, Long> {

}
