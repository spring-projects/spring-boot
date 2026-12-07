/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.autoconfigure.preinitialize;

/**
 * Interface used to preinitialize in the background code that may otherwise cause a delay
 * when first called. Implementations should be registered in {@code spring.factories}.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
@FunctionalInterface
public interface BackgroundPreinitializer {

	/**
	 * Perform any require preinitialization.
	 * @throws Exception on any initialization error
	 */
	void preinitialize() throws Exception;

}
