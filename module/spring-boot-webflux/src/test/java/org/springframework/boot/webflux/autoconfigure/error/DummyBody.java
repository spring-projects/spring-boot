/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webflux.autoconfigure.error;

import jakarta.validation.constraints.NotNull;

public class DummyBody {

	@NotNull
	@SuppressWarnings("NullAway.Init")
	private String content;

	public String getContent() {
		return this.content;
	}

	public void setContent(String content) {
		this.content = content;
	}

}
