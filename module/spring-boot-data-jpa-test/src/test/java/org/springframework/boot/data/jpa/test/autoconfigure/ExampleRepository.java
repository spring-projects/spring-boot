/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jpa.test.autoconfigure;

import org.springframework.data.repository.Repository;

/**
 * Example repository used with {@link DataJpaTest @DataJpaTest} tests.
 *
 * @author Phillip Webb
 */
interface ExampleRepository extends Repository<ExampleEntity, Long> {

	ExampleEntity findByReference(String reference);

}
