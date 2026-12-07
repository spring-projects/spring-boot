/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.springframework.boot.build.bom.Library.BomAlignment;
import org.springframework.boot.build.bom.Library.FirstParty;
import org.springframework.boot.build.bom.Library.Group;
import org.springframework.boot.build.bom.Library.LinkedModule;
import org.springframework.boot.build.bom.Library.LinkedVersion;
import org.springframework.boot.build.bom.Library.Links;
import org.springframework.boot.build.bom.Library.ProhibitedVersion;
import org.springframework.boot.build.bom.Library.VersionAlignment;
import org.springframework.boot.build.bom.bomr.version.DependencyVersion;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Library}.
 *
 * @author Phillip Webb
 */
class LibraryTests {

	@Test
	void getLinkRootNameWhenNoneSpecified() {
		String name = "Spring Framework";
		String calendarName = null;
		DependencyVersion version = DependencyVersion.parse("1.2.3");
		List<Group> groups = Collections.emptyList();
		List<ProhibitedVersion> prohibitedVersion = Collections.emptyList();
		FirstParty firstParty = null;
		VersionAlignment versionAlignment = null;
		BomAlignment alignsWithBom = null;
		String linkRootName = null;
		Links links = null;
		Map<LinkedModule, Links> moduleLinks = null;
		Library library = new Library(name, calendarName, version, groups, null, prohibitedVersion, firstParty,
				versionAlignment, alignsWithBom, linkRootName, links, moduleLinks);
		assertThat(library.getLinkRootName()).isEqualTo("spring-framework");
	}

	@Test
	void getLinkRootNameWhenSpecified() {
		String name = "Spring Data BOM";
		String calendarName = null;
		DependencyVersion version = DependencyVersion.parse("1.2.3");
		List<Group> groups = Collections.emptyList();
		List<ProhibitedVersion> prohibitedVersion = Collections.emptyList();
		FirstParty firstParty = null;
		VersionAlignment versionAlignment = null;
		BomAlignment alignsWithBom = null;
		String linkRootName = "spring-data";
		Links links = null;
		Map<LinkedModule, Links> moduleLinks = null;
		Library library = new Library(name, calendarName, version, groups, null, prohibitedVersion, firstParty,
				versionAlignment, alignsWithBom, linkRootName, links, moduleLinks);
		assertThat(library.getLinkRootName()).isEqualTo("spring-data");
	}

	@Nested
	class LinkedVersionTests {

		@Test
		void toMajorMinorGenerationWithRelease() {
			LinkedVersion version = new LinkedVersion(DependencyVersion.parse("1.2.3"));
			assertThat(version.forMajorMinorGeneration()).isEqualTo("1.2.x");
		}

		@Test
		void toMajorMinorGenerationWithSnapshot() {
			LinkedVersion version = new LinkedVersion(DependencyVersion.parse("2.0.0-SNAPSHOT"));
			assertThat(version.forMajorMinorGeneration()).isEqualTo("2.0.x-SNAPSHOT");
		}

	}

}
