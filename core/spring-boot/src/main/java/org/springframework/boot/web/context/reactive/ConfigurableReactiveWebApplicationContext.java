/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.context.reactive;

import org.springframework.context.ConfigurableApplicationContext;

/**
 * Interface to provide configuration for a reactive web application.
 *
 * @author Stephane Nicoll
 * @since 2.0.0
 */
public interface ConfigurableReactiveWebApplicationContext
		extends ConfigurableApplicationContext, ReactiveWebApplicationContext {

}
