/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.logging.java;

import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/**
 * Simple test {@link Formatter}.
 *
 * @author Dave Syer
 */
public class TestFormatter extends Formatter {

	@Override
	public String format(LogRecord record) {
		return String.format("foo: %s -- %s%n", record.getLoggerName(), record.getMessage());
	}

}
