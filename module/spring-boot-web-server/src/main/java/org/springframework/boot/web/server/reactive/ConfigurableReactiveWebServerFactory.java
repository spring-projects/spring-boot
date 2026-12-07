/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server.reactive;

import org.springframework.boot.web.server.ConfigurableWebServerFactory;

/**
 * Configurable {@link ReactiveWebServerFactory}.
 *
 * @author Brian Clozel
 * @since 4.0.0
 */
public interface ConfigurableReactiveWebServerFactory extends ConfigurableWebServerFactory, ReactiveWebServerFactory {

}
