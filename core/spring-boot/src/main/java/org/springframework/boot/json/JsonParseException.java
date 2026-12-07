/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.json;

import org.jspecify.annotations.Nullable;

/**
 * {@link IllegalArgumentException} thrown when source JSON is invalid.
 *
 * @author Anton Telechev
 * @author Phillip Webb
 * @since 2.0.1
 */
public class JsonParseException extends IllegalArgumentException {

	public JsonParseException() {
		this(null);
	}

	public JsonParseException(@Nullable Throwable cause) {
		super("Cannot parse JSON", cause);
	}

}
