/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.nio.file;

import java.io.File;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.boot.loader.net.protocol.jar.JarUrl;
import org.springframework.boot.loader.testsupport.TestJar;
import org.springframework.boot.loader.zip.AssertFileChannelDataBlocksClosed;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link NestedFileSystem} in combination with
 * {@code ZipFileSystem}.
 *
 * @author Phillip Webb
 */
@AssertFileChannelDataBlocksClosed
class NestedFileSystemZipFileSystemIntegrationTests {

	@TempDir
	File temp;

	@Test
	void zip() throws Exception {
		File file = new File(this.temp, "test.jar");
		TestJar.create(file);
		URI uri = JarUrl.create(file).toURI();
		try (FileSystem fs = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
			assertThat(Files.readAllBytes(fs.getPath("1.dat"))).containsExactly(0x1);
		}
	}

	@Test
	void nestedZip() throws Exception {
		File file = new File(this.temp, "test.jar");
		TestJar.create(file);
		URI uri = JarUrl.create(file, "nested.jar").toURI();
		try (FileSystem fs = FileSystems.newFileSystem(uri, Collections.emptyMap())) {
			assertThat(Files.readAllBytes(fs.getPath("3.dat"))).containsExactly(0x3);
		}
	}

	@Test
	void nestedZipWithoutNewFileSystem() throws Exception {
		File file = new File(this.temp, "test.jar");
		TestJar.create(file);
		URI uri = JarUrl.create(file, "nested.jar", "3.dat").toURI();
		Path path = Path.of(uri);
		assertThat(Files.readAllBytes(path)).containsExactly(0x3);
	}

	@Test // gh-38592
	void nestedZipSplitAndRestore() throws Exception {
		File file = new File(this.temp, "test.jar");
		TestJar.create(file);
		URI uri = JarUrl.create(file, "nested.jar", "3.dat").toURI();
		String[] components = uri.toString().split("!");
		System.out.println(List.of(components));
		try (FileSystem rootFs = FileSystems.newFileSystem(URI.create(components[0]), Collections.emptyMap())) {
			Path childPath = rootFs.getPath(components[1]);
			try (FileSystem childFs = FileSystems.newFileSystem(childPath)) {
				Path nestedRoot = childFs.getPath("/");
				assertThat(Files.list(nestedRoot)).hasSize(4);
				Path path = childFs.getPath(components[2]);
				assertThat(Files.readAllBytes(path)).containsExactly(0x3);
			}
		}
	}

}
