/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.bootstrap;

/**
 * A {@link BootstrapContext} that also provides configuration methods through the
 * {@link BootstrapRegistry} interface.
 *
 * @author Phillip Webb
 * @since 4.0.0
 * @see BootstrapRegistry
 * @see BootstrapContext
 * @see DefaultBootstrapContext
 */
public interface ConfigurableBootstrapContext extends BootstrapRegistry, BootstrapContext {

}
