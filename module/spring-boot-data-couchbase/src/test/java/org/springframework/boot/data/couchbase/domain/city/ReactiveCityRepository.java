/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.couchbase.domain.city;

import reactor.core.publisher.Mono;

import org.springframework.data.repository.Repository;

public interface ReactiveCityRepository extends Repository<City, Long> {

	Mono<City> save(City city);

	Mono<City> findById(Long id);

}
