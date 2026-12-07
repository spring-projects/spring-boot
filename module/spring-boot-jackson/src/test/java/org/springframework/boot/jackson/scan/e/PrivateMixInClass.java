/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.scan.e;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

import org.springframework.boot.jackson.JacksonMixin;
import org.springframework.boot.jackson.types.Name;
import org.springframework.boot.jackson.types.NameAndAge;

@JacksonMixin(type = { Name.class, NameAndAge.class })
class PrivateMixInClass {

	@JsonProperty("username")
	@Nullable String getName() {
		return null;
	}

}
