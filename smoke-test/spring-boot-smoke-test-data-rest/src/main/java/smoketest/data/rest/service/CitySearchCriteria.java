/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.rest.service;

import java.io.Serializable;

import org.springframework.util.Assert;

public class CitySearchCriteria implements Serializable {

	private static final long serialVersionUID = 1L;

	private final String name;

	public CitySearchCriteria(String name) {
		Assert.notNull(name, "'name' must not be null");
		this.name = name;
	}

	public String getName() {
		return this.name;
	}

}
