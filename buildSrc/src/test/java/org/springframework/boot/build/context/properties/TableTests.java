/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.context.properties;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Table}.
 *
 * @author Brian Clozel
 * @author Moritz Halbritter
 */
class TableTests {

	private static final String NEWLINE = System.lineSeparator();

	private static final Snippet SNIPPET = new Snippet("my", "title", null);

	@Test
	void simpleTable() {
		Table table = new Table();
		table.addRow(new SingleRow(SNIPPET, new ConfigurationProperty("spring.test.prop", "java.lang.String",
				"something", "This is a description.", false, null)));
		table.addRow(new SingleRow(SNIPPET, new ConfigurationProperty("spring.test.other", "java.lang.String",
				"other value", "This is another description.", false, null)));
		Asciidoc asciidoc = new Asciidoc();
		table.write(asciidoc);
		// @formatter:off
		assertThat(asciidoc).hasToString("[cols=\"4,3,3\", options=\"header\"]" + NEWLINE +
		"|===" + NEWLINE +
		"|Name|Description|Default Value" + NEWLINE + NEWLINE +
		"|[[my.spring.test.other]]xref:#my.spring.test.other[`+spring.test.other+`]" + NEWLINE +
		"|+++This is another description.+++" + NEWLINE +
		"|`+other value+`" + NEWLINE + NEWLINE +
		"|[[my.spring.test.prop]]xref:#my.spring.test.prop[`+spring.test.prop+`]" + NEWLINE +
		"|+++This is a description.+++" + NEWLINE +
		"|`+something+`" + NEWLINE + NEWLINE +
		"|===" + NEWLINE);
		// @formatter:on
	}

}
