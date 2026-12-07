/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.mongodb.test.autoconfigure;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

/**
 * Example reactive repository used with {@link DataMongoTest @DataMongoTest} tests.
 *
 * @author Stephane Nicoll
 */
interface ExampleReactiveRepository extends ReactiveMongoRepository<ExampleDocument, String> {

}
