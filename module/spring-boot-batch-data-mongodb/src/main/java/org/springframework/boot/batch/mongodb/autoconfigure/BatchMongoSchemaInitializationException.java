/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.batch.mongodb.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.dao.DataAccessException;

/**
 * Thrown when the Spring Batch repository schema cannot be initialized.
 *
 * @author Stephane Nicoll
 * @since 4.1.0
 */
public class BatchMongoSchemaInitializationException extends DataAccessException {

	public BatchMongoSchemaInitializationException(String msg, @Nullable Throwable cause) {
		super(msg, cause);
	}

}
