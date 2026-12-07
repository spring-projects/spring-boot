/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.redis.test.autoconfigure;

import org.springframework.data.repository.CrudRepository;

/**
 * Example repository used with {@link DataRedisTest @DataRedisTest} tests.
 *
 * @author Jayaram Pradhan
 */
interface ExampleRepository extends CrudRepository<PersonHash, String> {

}
