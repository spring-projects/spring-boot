/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.autoconfigure.json;

import org.springframework.boot.test.autoconfigure.TestSliceTestContextBootstrapper;
import org.springframework.test.context.TestContextBootstrapper;

/**
 * {@link TestContextBootstrapper} for {@link JsonTest @JsonTest} support.
 *
 * @author Artsiom Yudovin
 */
class JsonTestContextBootstrapper extends TestSliceTestContextBootstrapper<JsonTest> {

}
