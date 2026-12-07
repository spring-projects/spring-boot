/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.features.developingautoconfiguration.testing;

public class MyService {

	private final String name;

	public MyService(String name) {
		this.name = name;
	}

	public String getName() {
		return this.name;
	}

}
