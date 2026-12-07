/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson.scan.b;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.boot.jackson.JacksonMixin;
import org.springframework.boot.jackson.types.NameAndAge;

@JacksonMixin(type = NameAndAge.class)
public abstract class RenameMixInAbstractClass {

	@JsonProperty("username")
	abstract String getName();

}
