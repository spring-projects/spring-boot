/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.lombok;

import lombok.Data;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Configuration properties with default values.
 *
 * @author Stephane Nicoll
 */
@Data
@TestConfigurationProperties("default")
@SuppressWarnings("unused")
public class LombokDefaultValueProperties {

	private String description = "my description";

}
