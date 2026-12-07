/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webmvc.test.autoconfigure.mockmvc;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.boot.jackson.ObjectValueSerializer;

/**
 * {@link ObjectValueSerializer} for {@link ExampleResult}.
 *
 * @author Stephane Nicoll
 */
@JacksonComponent
public class ExampleResultSerializer extends ObjectValueSerializer<ExampleResult> {

	@Override
	protected void serializeObject(ExampleResult item, JsonGenerator jsonWriter, SerializationContext context) {
		jsonWriter.writeStringProperty("identifier", item.id());
	}

}
