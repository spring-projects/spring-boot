/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jarmode.tools;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.loader.jarmode.JarModeErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Tests for {@link ToolsJarMode}.
 *
 * @author Moritz Halbritter
 * @author Hyeongjun Cho
 */
class ToolsJarModeTests extends AbstractJarModeTests {

	private ToolsJarMode mode;

	private TestPrintStream out;

	@BeforeEach
	void setUp() throws IOException {
		this.out = new TestPrintStream(this);
		Context context = new Context(createArchive(), this.tempDir);
		this.mode = new ToolsJarMode(context, this.out);
	}

	@Test
	void shouldAcceptToolsMode() {
		assertThat(this.mode.accepts("tools")).isTrue();
		assertThat(this.mode.accepts("something-else")).isFalse();
	}

	@Test
	void noParametersShowsHelp() {
		run();
		assertThat(this.out).hasSameContentAsResource("tools-help-output.txt");
	}

	@Test
	void helpForExtract() {
		run("help", "extract");
		assertThat(this.out).hasSameContentAsResource("tools-help-extract-output.txt");
	}

	@Test
	void helpForListLayers() {
		run("help", "list-layers");
		assertThat(this.out).hasSameContentAsResource("tools-help-list-layers-output.txt");
	}

	@Test
	void helpForSbom() {
		run("help", "sbom");
		assertThat(this.out).hasSameContentAsResource("tools-help-sbom-output.txt");
	}

	@Test
	void helpForHelp() {
		run("help", "help");
		assertThat(this.out).hasSameContentAsResource("tools-help-help-output.txt");
	}

	@Test
	void helpForUnknownCommand() {
		run("help", "unknown-command");
		assertThat(this.out).hasSameContentAsResource("tools-help-unknown-command-output.txt");
	}

	@Test
	void unknownCommandShowsErrorAndHelp() {
		run("something-invalid");
		assertThat(this.out).hasSameContentAsResource("tools-error-command-unknown-output.txt");
	}

	@Test
	void unknownOptionShowsErrorAndCommandHelp() {
		run("extract", "--something-invalid");
		assertThat(this.out).hasSameContentAsResource("tools-error-option-unknown-output.txt");
	}

	@Test
	void optionMissingRequiredValueShowsErrorAndCommandHelp() {
		run("extract", "--destination");
		assertThat(this.out).hasSameContentAsResource("tools-error-option-missing-value-output.txt");
	}

	@Test
	void commandFailureIsThrownAsJarModeErrorException() {
		assertThatExceptionOfType(JarModeErrorException.class).isThrownBy(() -> run("list-layers"));
	}

	private void run(String... args) {
		this.mode.run("tools", args);
	}

}
