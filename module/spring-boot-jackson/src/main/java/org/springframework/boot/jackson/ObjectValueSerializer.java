/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * Helper base class for {@link ValueSerializer} implementations that serialize objects.
 *
 * @param <T> the supported object type
 * @author Phillip Webb
 * @since 4.0.0
 * @see ObjectValueDeserializer
 */
public abstract class ObjectValueSerializer<T> extends ValueSerializer<T> {

	@Override
	public final void serialize(T value, JsonGenerator jgen, SerializationContext context) {
		jgen.writeStartObject();
		serializeObject(value, jgen, context);
		jgen.writeEndObject();
	}

	/**
	 * Serialize JSON content into the value type this serializer handles.
	 * @param value the source value
	 * @param jgen the JSON generator
	 * @param context the serialization context
	 */
	protected abstract void serializeObject(T value, JsonGenerator jgen, SerializationContext context);

}
