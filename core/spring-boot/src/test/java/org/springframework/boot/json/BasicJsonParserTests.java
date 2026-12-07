/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.json;

/**
 * Tests for {@link BasicJsonParser}.
 *
 * @author Dave Syer
 */
class BasicJsonParserTests extends AbstractJsonParserTests {

	@Override
	protected JsonParser getParser() {
		return new BasicJsonParser();
	}

}
