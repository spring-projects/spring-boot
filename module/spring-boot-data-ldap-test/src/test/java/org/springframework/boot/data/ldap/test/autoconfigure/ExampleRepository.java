/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.ldap.test.autoconfigure;

import org.springframework.data.ldap.repository.LdapRepository;

/**
 * Example repository used with {@link DataLdapTest @DataLdapTest} tests.
 *
 * @author Eddú Meléndez
 */
interface ExampleRepository extends LdapRepository<ExampleEntry> {

}
