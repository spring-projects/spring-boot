/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.source.generation;

import org.springframework.boot.configurationsample.TestConfigurationPropertiesSource;
import org.springframework.boot.configurationsample.TestDefaultValue;

/**
 * Sample record properties source.
 *
 * @param name Description of this simple property.
 * @param enabled Whether it is enabled.
 * @author Stephane Nicoll
 */
@TestConfigurationPropertiesSource
public record RecordPropertiesSources(@TestDefaultValue("boot") String name, boolean enabled) {
}
