/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.actuator.metrics.supported.mongodb.command;

import com.mongodb.event.CommandEvent;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.binder.mongodb.MongoCommandTagsProvider;

class CustomCommandTagsProvider implements MongoCommandTagsProvider {

	@Override
	public Iterable<Tag> commandTags(CommandEvent commandEvent) {
		return java.util.Collections.emptyList();
	}

}
