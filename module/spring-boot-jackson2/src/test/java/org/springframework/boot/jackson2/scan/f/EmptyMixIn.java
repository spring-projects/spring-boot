/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jackson2.scan.f;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.boot.jackson2.JsonMixin;

@JsonMixin
@Deprecated(since = "4.0.0", forRemoval = true)
@SuppressWarnings("removal")
public interface EmptyMixIn {

	@JsonProperty("username")
	String getName();

}
