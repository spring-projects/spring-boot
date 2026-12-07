/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.neo4j.test.autoconfigure;

import org.springframework.data.neo4j.repository.ReactiveNeo4jRepository;

/**
 * Example reactive repository used with {@link DataNeo4jTest @DataNeo4jTest} tests.
 *
 * @author Stephane Nicoll
 */
interface ExampleReactiveRepository extends ReactiveNeo4jRepository<ExampleGraph, Long> {

}
