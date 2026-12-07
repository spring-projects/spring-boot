/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.actuator.metrics.supported.mongodb.connectionpool;

import com.mongodb.event.ConnectionPoolCreatedEvent;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.binder.mongodb.MongoConnectionPoolTagsProvider;

public class CustomConnectionPoolTagsProvider implements MongoConnectionPoolTagsProvider {

	@Override
	public Iterable<Tag> connectionPoolTags(ConnectionPoolCreatedEvent event) {
		return java.util.Collections.emptyList();
	}

}
