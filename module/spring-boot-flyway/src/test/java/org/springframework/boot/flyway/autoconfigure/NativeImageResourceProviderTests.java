/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.flyway.autoconfigure;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.flywaydb.core.api.Location;
import org.flywaydb.core.api.ResourceProvider;
import org.flywaydb.core.api.resource.LoadableResource;
import org.flywaydb.core.internal.scanner.Scanner;
import org.junit.jupiter.api.Test;

import org.springframework.boot.testsupport.classpath.ForkedClassPath;
import org.springframework.boot.testsupport.classpath.resources.WithResource;
import org.springframework.util.FileCopyUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link NativeImageResourceProvider}.
 *
 * @author Dongliang Xie
 * @author Stephane Nicoll
 */
class NativeImageResourceProviderTests {

	@Test
	@ForkedClassPath
	@WithResource(name = "db/migration/nested/V2__users.sql", content = "select 1;")
	void nativeImageResourceProviderShouldReadNestedMigrations() throws IOException {
		System.setProperty("org.graalvm.nativeimage.imagecode", "true");
		try {
			Scanner<?> scanner = mock();
			given(scanner.getResources("V", ".sql")).willReturn(Collections.emptyList());
			Location location = Location.fromPath("classpath:", "db/migration");
			ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
			ResourceProvider resourceProvider = new NativeImageResourceProvider(scanner, classLoader, List.of(location),
					StandardCharsets.UTF_8, true);
			Collection<LoadableResource> migrations = resourceProvider.getResources("V", new String[] { ".sql" });
			assertThat(migrations).hasSize(1);
			LoadableResource migration = migrations.iterator().next();
			assertThat(FileCopyUtils.copyToString(migration.read())).isEqualTo("select 1;");
		}
		finally {
			System.clearProperty("org.graalvm.nativeimage.imagecode");
		}
	}

}
