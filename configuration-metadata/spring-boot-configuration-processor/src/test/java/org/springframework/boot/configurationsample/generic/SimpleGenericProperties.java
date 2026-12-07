/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.generic;

import java.time.Duration;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Simple properties with resolved generic information.
 *
 * @author Stephane Nicoll
 */
@TestConfigurationProperties("generic")
public class SimpleGenericProperties extends AbstractIntermediateGenericProperties<Duration> {

}
