/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.context.reactive;

import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Specialization of {@link ConfigurableEnvironment} for reactive application contexts.
 *
 * @author Phillip Webb
 * @since 2.0.0
 * @see ConfigurableReactiveWebApplicationContext#getEnvironment()
 */
public interface ConfigurableReactiveWebEnvironment extends ConfigurableEnvironment {

}
