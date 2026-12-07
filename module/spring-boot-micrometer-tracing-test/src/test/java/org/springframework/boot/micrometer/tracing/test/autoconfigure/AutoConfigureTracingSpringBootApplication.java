/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.test.autoconfigure;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Example {@link SpringBootApplication @SpringBootApplication} for use with
 * {@link AutoConfigureTracing @AutoConfigureTracing} tests.
 *
 * @author Chris Bono
 * @author Moritz Halbritter
 */
@SpringBootConfiguration
@EnableAutoConfiguration
class AutoConfigureTracingSpringBootApplication {

}
