/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.jar;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.boot.loader.zip.ZipContent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link MetaInfVersionsInfo}.
 *
 * @author Phillip Webb
 */
class MetaInfVersionsInfoTests {

	@Test
	void getParsesVersionsAndEntries() {
		List<ZipContent.Entry> entries = new ArrayList<>();
		entries.add(mockEntry("META-INF/"));
		entries.add(mockEntry("META-INF/MANIFEST.MF"));
		entries.add(mockEntry("META-INF/versions/"));
		entries.add(mockEntry("META-INF/versions/9/"));
		entries.add(mockEntry("META-INF/versions/9/Foo.class"));
		entries.add(mockEntry("META-INF/versions/11/"));
		entries.add(mockEntry("META-INF/versions/11/Foo.class"));
		entries.add(mockEntry("META-INF/versions/10/"));
		entries.add(mockEntry("META-INF/versions/10/Foo.class"));
		MetaInfVersionsInfo info = MetaInfVersionsInfo.get(entries.size(), entries::get);
		assertThat(info.versions()).containsExactly(9, 10, 11);
		assertThat(info.directories()).containsExactly("META-INF/versions/9/", "META-INF/versions/10/",
				"META-INF/versions/11/");
	}

	@Test
	void getWhenHasBadEntryParsesGoodVersionsAndEntries() {
		List<ZipContent.Entry> entries = new ArrayList<>();
		entries.add(mockEntry("META-INF/versions/9/Foo.class"));
		entries.add(mockEntry("META-INF/versions/0x11/Foo.class"));
		MetaInfVersionsInfo info = MetaInfVersionsInfo.get(entries.size(), entries::get);
		assertThat(info.versions()).containsExactly(9);
		assertThat(info.directories()).containsExactly("META-INF/versions/9/");
	}

	@Test
	void getWhenHasNoEntriesReturnsNone() {
		List<ZipContent.Entry> entries = new ArrayList<>();
		MetaInfVersionsInfo info = MetaInfVersionsInfo.get(entries.size(), entries::get);
		assertThat(info.versions()).isEmpty();
		assertThat(info.directories()).isEmpty();
		assertThat(info).isSameAs(MetaInfVersionsInfo.NONE);
	}

	@Test
	void toleratesUnexpectedFileEntryInMetaInfVersions() {
		List<ZipContent.Entry> entries = new ArrayList<>();
		entries.add(mockEntry("META-INF/"));
		entries.add(mockEntry("META-INF/MANIFEST.MF"));
		entries.add(mockEntry("META-INF/versions/"));
		entries.add(mockEntry("META-INF/versions/unexpected"));
		entries.add(mockEntry("META-INF/versions/9/"));
		entries.add(mockEntry("META-INF/versions/9/Foo.class"));
		MetaInfVersionsInfo info = MetaInfVersionsInfo.get(entries.size(), entries::get);
		assertThat(info.versions()).containsExactly(9);
		assertThat(info.directories()).containsExactly("META-INF/versions/9/");
	}

	private ZipContent.Entry mockEntry(String name) {
		ZipContent.Entry entry = mock(ZipContent.Entry.class);
		given(entry.getName()).willReturn(name);
		given(entry.hasNameStartingWith(any()))
			.willAnswer((invocation) -> name.startsWith(invocation.getArgument(0, CharSequence.class).toString()));
		given(entry.isDirectory()).willAnswer((invocation) -> name.endsWith("/"));
		return entry;
	}

}
