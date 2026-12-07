/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.net.protocol.jar;

import java.io.File;
import java.util.function.Consumer;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.boot.loader.testsupport.TestJar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;

/**
 * Tests for {@link UrlNestedJarFile}.
 *
 * @author Phillip Webb
 */
class UrlNestedJarFileTests {

	@TempDir
	File temp;

	private UrlNestedJarFile jarFile;

	@Mock
	private Consumer<JarFile> closeAction;

	@BeforeEach
	void setup() throws Exception {
		MockitoAnnotations.openMocks(this);
		File file = new File(this.temp, "test.jar");
		TestJar.create(file);
		this.jarFile = new UrlNestedJarFile(file, "multi-release.jar", Runtime.version(), this.closeAction);
	}

	@AfterEach
	void cleanup() throws Exception {
		this.jarFile.close();
	}

	@Test
	void getEntryWhenNotfoundReturnsNull() {
		assertThat(this.jarFile.getEntry("missing")).isNull();
	}

	@Test
	void getEntryWhenFoundReturnsUrlJarEntry() {
		assertThat(this.jarFile.getEntry("multi-release.dat")).isInstanceOf(UrlJarEntry.class);
	}

	@Test
	void getManifestReturnsNewCopy() throws Exception {
		Manifest manifest1 = this.jarFile.getManifest();
		Manifest manifest2 = this.jarFile.getManifest();
		assertThat(manifest1).isNotSameAs(manifest2);
	}

	@Test
	void closeCallsCloseAction() throws Exception {
		this.jarFile.close();
		then(this.closeAction).should().accept(this.jarFile);
	}

}
