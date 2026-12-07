/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.ldap.autoconfigure.domain.person;

import javax.naming.Name;

import org.springframework.data.repository.Repository;

public interface PersonRepository extends Repository<Person, Name> {

}
