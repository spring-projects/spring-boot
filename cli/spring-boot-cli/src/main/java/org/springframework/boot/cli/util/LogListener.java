/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.cli.util;

import org.jspecify.annotations.Nullable;

/**
 * Listener that can be attached to the {@link Log} to capture calls.
 *
 * @author Phillip Webb
 */
interface LogListener {

	void info(@Nullable String message);

	void infoPrint(@Nullable String message);

	void error(@Nullable String message);

	void error(Exception ex);

}
