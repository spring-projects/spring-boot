/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.r2dbc.test.autoconfigure;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

/**
 * Example {@link ReactiveCrudRepository} used with {@link DataR2dbcTest} tests.
 *
 * @author Mark Paluch
 */
public interface ExampleRepository extends ReactiveCrudRepository<Example, String> {

}
