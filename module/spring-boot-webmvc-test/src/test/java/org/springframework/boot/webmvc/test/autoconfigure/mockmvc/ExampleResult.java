/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

import org.springframework.boot.jackson.JacksonComponent;

/**
 * Example result that requires a {@link JacksonComponent}.
 *
 * @param id sample data
 * @author Stephane Nicoll
 */
public record ExampleResult(String id) {
}
