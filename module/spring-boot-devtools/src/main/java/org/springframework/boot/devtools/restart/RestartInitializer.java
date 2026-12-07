/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.restart;

import java.net.URL;

import org.jspecify.annotations.Nullable;

/**
 * Strategy interface used to initialize a {@link Restarter}.
 *
 * @author Phillip Webb
 * @since 1.3.0
 * @see DefaultRestartInitializer
 */
@FunctionalInterface
public interface RestartInitializer {

	/**
	 * {@link RestartInitializer} that doesn't return any URLs.
	 */
	RestartInitializer NONE = (thread) -> null;

	/**
	 * Return the initial set of URLs for the {@link Restarter} or {@code null} if no
	 * initial restart is required.
	 * @param thread the source thread
	 * @return initial URLs or {@code null}
	 */
	URL @Nullable [] getInitialUrls(Thread thread);

}
