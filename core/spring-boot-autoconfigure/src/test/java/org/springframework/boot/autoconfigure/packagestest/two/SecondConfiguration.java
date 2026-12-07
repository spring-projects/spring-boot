/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.packagestest.two;

import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.context.annotation.Configuration;

/**
 * Sample configuration used in {@code AutoConfigurationPackagesTests}.
 *
 * @author Oliver Gierke
 */
@Configuration(proxyBeanMethods = false)
@AutoConfigurationPackage
public class SecondConfiguration {

}
