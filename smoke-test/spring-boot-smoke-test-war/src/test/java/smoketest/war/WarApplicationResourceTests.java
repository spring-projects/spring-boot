/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.war;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class WarApplicationResourceTests {

	// gh-6371

	@Value("${demo.string.value}")
	private @Nullable String demoStringValue;

	@Test
	void contextLoads() {
		assertThat(this.demoStringValue).isEqualTo("demo");
	}

}
