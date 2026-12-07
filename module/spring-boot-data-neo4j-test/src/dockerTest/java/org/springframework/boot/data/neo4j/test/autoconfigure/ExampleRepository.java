/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.neo4j.test.autoconfigure;

import org.springframework.data.neo4j.repository.Neo4jRepository;

/**
 * Example repository used with {@link DataNeo4jTest @DataNeo4jTest} tests.
 *
 * @author Eddú Meléndez
 */
interface ExampleRepository extends Neo4jRepository<ExampleGraph, Long> {

}
