/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.neo4j.domain.country;

import org.springframework.data.neo4j.repository.ReactiveNeo4jRepository;

public interface ReactiveCountryRepository extends ReactiveNeo4jRepository<Country, Long> {

}
