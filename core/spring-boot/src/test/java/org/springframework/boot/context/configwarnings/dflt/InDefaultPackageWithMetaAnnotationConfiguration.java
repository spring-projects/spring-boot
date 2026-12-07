/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.configwarnings.dflt;

import org.springframework.boot.context.configwarnings.annotation.MetaComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@MetaComponentScan
public class InDefaultPackageWithMetaAnnotationConfiguration {

}
