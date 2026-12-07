/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jdbc.test.autoconfigure;

import org.springframework.boot.test.autoconfigure.TestSliceTestContextBootstrapper;
import org.springframework.test.context.TestContextBootstrapper;

/**
 * {@link TestContextBootstrapper} for {@link JdbcTest @JdbcTest} support.
 *
 * @author Artsiom Yudovin
 * @author Yanming Zhou
 */
class JdbcTestContextBootstrapper extends TestSliceTestContextBootstrapper<JdbcTest> {

}
