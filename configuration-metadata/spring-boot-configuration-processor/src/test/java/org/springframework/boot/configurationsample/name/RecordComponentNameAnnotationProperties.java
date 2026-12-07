/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.name;

import org.springframework.boot.configurationsample.TestConfigurationProperties;
import org.springframework.boot.configurationsample.TestDefaultValue;
import org.springframework.boot.configurationsample.TestName;

/**
 * Record properties making use of {@code @Name}.
 *
 * @param imports Imports to apply.
 * @param defaultValue Whether default mode is enabled.
 * @author Andy Wilkinson
 * @author Stephane Nicoll
 */
@TestConfigurationProperties("named")
public record RecordComponentNameAnnotationProperties(@TestName("import") String imports,
		@TestName("default") @TestDefaultValue("true") boolean defaultValue) {

}
