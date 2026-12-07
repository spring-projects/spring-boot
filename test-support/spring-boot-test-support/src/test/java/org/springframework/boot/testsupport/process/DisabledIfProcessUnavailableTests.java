/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.process;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.fail;

/**
 * Tests for {@link DisabledIfProcessUnavailable}.
 *
 * @author Phillip Webb
 */
@DisabledIfProcessUnavailable("iverymuchdontexist")
class DisabledIfProcessUnavailableTests {

	@Test
	void test() {
		fail("I should have been disabled");
	}

}
