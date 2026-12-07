/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.convert;

/**
 * Converter to support mapping of YAML style {@code "false"} and {@code "true"} to enums
 * {@code ON} and {@code OFF}.
 *
 * @author Madhura Bhave
 */
final class LenientBooleanToEnumConverterFactory extends LenientObjectToEnumConverterFactory<Boolean> {

}
