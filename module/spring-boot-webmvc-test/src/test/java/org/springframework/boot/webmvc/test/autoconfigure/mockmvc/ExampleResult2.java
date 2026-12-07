/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

/**
 * Example result that requires a {@link org.springframework.boot.jackson2.JsonComponent}.
 *
 * @param id sample data
 * @author Stephane Nicoll
 * @deprecated since 4.0.0 for removal in 4.3.0 in favor of Jackson 3
 */
@Deprecated(since = "4.0.0", forRemoval = true)
public record ExampleResult2(String id) {
}
