/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.autoconfigure.jsontest.app;

import java.util.Date;
import java.util.UUID;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationContext;

import org.springframework.boot.jackson.JacksonComponent;
import org.springframework.boot.jackson.ObjectValueDeserializer;
import org.springframework.boot.jackson.ObjectValueSerializer;
import org.springframework.boot.test.autoconfigure.json.JsonTest;

/**
 * Example {@link JacksonComponent @JacksonComponent} for use with
 * {@link JsonTest @JsonTest} tests.
 *
 * @author Phillip Webb
 */
@JacksonComponent
public class ExampleJacksonComponent {

	static class Serializer extends ObjectValueSerializer<ExampleCustomObject> {

		@Override
		protected void serializeObject(ExampleCustomObject value, JsonGenerator jgen, SerializationContext context) {
			jgen.writeStringProperty("value", value.value());
			Date date = value.date();
			if (date != null) {
				jgen.writeNumberProperty("date", date.getTime());
			}
			UUID uuid = value.uuid();
			if (uuid != null) {
				jgen.writeStringProperty("uuid", uuid.toString());
			}
		}

	}

	static class Deserializer extends ObjectValueDeserializer<ExampleCustomObject> {

		@Override
		protected ExampleCustomObject deserializeObject(JsonParser jsonParser, DeserializationContext context,
				JsonNode tree) {
			String value = nullSafeValue(tree.get("value"), String.class);
			Date date = nullSafeValue(tree.get("date"), Long.class, Date::new);
			UUID uuid = nullSafeValue(tree.get("uuid"), String.class, UUID::fromString);
			return new ExampleCustomObject(value, date, uuid);
		}

	}

}
