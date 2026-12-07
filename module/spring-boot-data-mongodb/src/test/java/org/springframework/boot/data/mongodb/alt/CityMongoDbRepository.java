/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.mongodb.alt;

import org.springframework.boot.data.mongodb.autoconfigure.domain.city.City;
import org.springframework.data.repository.Repository;

public interface CityMongoDbRepository extends Repository<City, Long> {

}
