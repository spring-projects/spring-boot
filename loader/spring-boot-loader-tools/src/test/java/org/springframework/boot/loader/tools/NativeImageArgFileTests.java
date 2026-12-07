/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.tools;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Tests for @{link NativeImageArgFile}.
 *
 * @author Moritz Halbritter
 */
class NativeImageArgFileTests {

	@Test
	void writeIfNecessaryWhenHasExcludesWritesLines() {
		NativeImageArgFile argFile = new NativeImageArgFile(List.of("path/to/dependency-1.jar", "dependency-2.jar"));
		List<String> lines = new ArrayList<>();
		argFile.writeIfNecessary(lines::addAll);
		assertThat(lines).containsExactly("--exclude-config", "\\Qdependency-1.jar\\E", "^/META-INF/native-image/.*",
				"--exclude-config", "\\Qdependency-2.jar\\E", "^/META-INF/native-image/.*");
	}

	@Test
	void writeIfNecessaryWhenHasNothingDoesNotCallConsumer() {
		NativeImageArgFile argFile = new NativeImageArgFile(Collections.emptyList());
		argFile.writeIfNecessary((lines) -> fail("Should not be called"));
	}

}
