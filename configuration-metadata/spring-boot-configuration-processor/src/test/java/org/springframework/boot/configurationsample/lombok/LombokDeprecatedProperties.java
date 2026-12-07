/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.lombok;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Deprecated configuration properties.
 *
 * @author Stephane Nicoll
 * @deprecated deprecated
 */
@Getter
@Setter
@TestConfigurationProperties("deprecated")
@Deprecated
@SuppressWarnings("unused")
public class LombokDeprecatedProperties {

	private String name;

	private String description;

}
