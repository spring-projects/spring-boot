/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.autoconfigure;

import org.springframework.boot.test.context.TestConfiguration;

/**
 * Example {@link TestConfiguration @TestConfiguration} for
 * {@link OverrideAutoConfiguration @OverrideAutoConfiguration} tests.
 *
 * @author Phillip Webb
 */
@TestConfiguration(proxyBeanMethods = false)
public class ExampleTestConfig {

}
