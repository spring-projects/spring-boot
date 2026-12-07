/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.jpa.test.autoconfigure;

import org.springframework.boot.test.autoconfigure.TestSliceTestContextBootstrapper;
import org.springframework.test.context.TestContextBootstrapper;

/**
 * {@link TestContextBootstrapper} for {@link DataJpaTest @DataJpaTest} support.
 *
 * @author Artsiom Yudovin
 */
class DataJpaTestContextBootstrapper extends TestSliceTestContextBootstrapper<DataJpaTest> {

}
