/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.json;

/**
 * Tests for {@link GsonJsonParser}.
 *
 * @author Dave Syer
 */
class GsonJsonParserTests extends AbstractJsonParserTests {

	@Override
	protected JsonParser getParser() {
		return new GsonJsonParser();
	}

	@Override
	void listWithRepeatedOpenArray(String input) {
		// Gson does not protect against deeply nested JSON
	}

}
