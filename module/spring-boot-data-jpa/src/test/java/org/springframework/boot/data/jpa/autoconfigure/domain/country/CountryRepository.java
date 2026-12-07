/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jpa.autoconfigure.domain.country;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CountryRepository extends JpaRepository<Country, Long>, RevisionRepository<Country, Long, Integer> {

}
