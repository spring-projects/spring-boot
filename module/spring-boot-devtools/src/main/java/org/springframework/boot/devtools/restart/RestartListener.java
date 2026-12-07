/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.restart;

/**
 * Listener that is notified of application restarts.
 *
 * @author Andy Wilkinson
 * @since 1.3.0
 */
@FunctionalInterface
public interface RestartListener {

	/**
	 * Called before an application restart.
	 */
	void beforeRestart();

}
