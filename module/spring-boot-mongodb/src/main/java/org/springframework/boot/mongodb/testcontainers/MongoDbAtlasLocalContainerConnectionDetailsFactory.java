/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mongodb.testcontainers;

import org.testcontainers.mongodb.MongoDBAtlasLocalContainer;

import org.springframework.boot.mongodb.autoconfigure.MongoConnectionDetails;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

/**
 * {@link ContainerConnectionDetailsFactory} to create {@link MongoConnectionDetails} from
 * a {@link ServiceConnection @ServiceConnection}-annotated
 * {@link MongoDBAtlasLocalContainer}.
 *
 * @author Wouter Blancquaert
 */
class MongoDbAtlasLocalContainerConnectionDetailsFactory
		extends AbstractMongoContainerConnectionDetailsFactory<MongoDBAtlasLocalContainer> {

	MongoDbAtlasLocalContainerConnectionDetailsFactory() {
		super(MongoDBAtlasLocalContainer::getDatabaseConnectionString);
	}

}
