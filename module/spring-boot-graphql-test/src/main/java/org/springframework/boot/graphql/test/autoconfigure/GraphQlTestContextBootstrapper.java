/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.graphql.test.autoconfigure;

import org.springframework.boot.test.autoconfigure.TestSliceTestContextBootstrapper;
import org.springframework.test.context.TestContextBootstrapper;

/**
 * {@link TestContextBootstrapper} for {@link GraphQlTest @GraphQlTest}.
 *
 * @author Brian Clozel
 */
class GraphQlTestContextBootstrapper extends TestSliceTestContextBootstrapper<GraphQlTest> {

}
