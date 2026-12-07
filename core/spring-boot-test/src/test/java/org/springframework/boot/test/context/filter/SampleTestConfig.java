/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.context.filter;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@TestComponent
public class SampleTestConfig {

}
