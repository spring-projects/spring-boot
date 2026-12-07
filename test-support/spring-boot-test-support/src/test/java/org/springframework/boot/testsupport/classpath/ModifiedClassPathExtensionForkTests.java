/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testsupport.classpath;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ForkedClassPath @ForkedClassPath}.
 *
 * @author Christoph Dreis
 */
@ForkedClassPath
class ModifiedClassPathExtensionForkTests {

	@Test
	void modifiedClassLoaderIsUsed() {
		ClassLoader classLoader = getClass().getClassLoader();
		assertThat(classLoader.getClass().getName()).isEqualTo(ModifiedClassPathClassLoader.class.getName());
	}

}
