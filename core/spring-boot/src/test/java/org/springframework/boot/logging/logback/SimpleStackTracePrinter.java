/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.logging.logback;

import java.io.IOException;

import org.springframework.boot.logging.StackTracePrinter;
import org.springframework.util.ClassUtils;

/**
 * Simple {@link StackTracePrinter} used for testing.
 *
 * @author Phillip Webb
 */
class SimpleStackTracePrinter implements StackTracePrinter {

	@Override
	public void printStackTrace(Throwable throwable, Appendable out) throws IOException {
		out.append("stacktrace:" + ClassUtils.getShortName(throwable.getClass()));
	}

}
