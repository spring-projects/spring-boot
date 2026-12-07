/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.batch.mongodb.autoconfigure;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.util.StreamUtils;

/**
 * Initializes the Spring Batch job repository schema (collections and indexes) in MongoDB
 * by executing commands from a newline-delimited JSON script.
 *
 * @author Stephane Nicoll
 */
class BatchMongoSchemaInitializer {

	private static final Log logger = LogFactory.getLog(BatchMongoSchemaInitializer.class);

	private final MongoOperations mongoOperations;

	BatchMongoSchemaInitializer(MongoOperations mongoOperations) {
		this.mongoOperations = mongoOperations;
	}

	void initialize(Resource schema) throws IOException {
		StreamUtils.copyToString(schema.getInputStream(), StandardCharsets.UTF_8)
			.lines()
			.filter((line) -> !line.isBlank())
			.forEach((command) -> {
				try {
					executeCommand(command);
				}
				catch (Exception ex) {
					throw new BatchMongoSchemaInitializationException(
							"Failed to initialize Batch repository schema using '%s', command failed: %s"
								.formatted(schema, command),
							ex);
				}
			});
	}

	private void executeCommand(String command) {
		if (logger.isTraceEnabled()) {
			logger.trace("Executing command: " + command);
		}
		this.mongoOperations.executeCommand(command);
	}

}
