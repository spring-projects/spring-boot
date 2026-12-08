/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.boot.build.bom.bomr.version.DependencyVersion;
import org.springframework.boot.build.properties.BuildType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedCaseInsensitiveMap;
import org.springframework.web.client.RestClient;

/**
 * Release schedule for Spring projects, retrieved from
 * <a href="https://calendar.spring.io">https://calendar.spring.io</a>.
 *
 * @author Andy Wilkinson
 */
class ReleaseSchedule {

	private final RestClient rest;

	private final Pattern libraryAndVersion;

	ReleaseSchedule(BuildType buildType) {
		this(buildType, RestClient.create());
	}

	ReleaseSchedule(BuildType buildType, RestClient rest) {
		this.rest = rest;
		this.libraryAndVersion = (buildType == BuildType.OPEN_SOURCE)
				? Pattern.compile("([A-Za-z0-9 ]+) ([0-9A-Za-z.-]+)")
				: Pattern.compile("([A-Za-z0-9 ]+) ([0-9A-Za-z.-]+)( \\(Enterprise\\))?");
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	Map<String, List<Release>> releasesBetween(OffsetDateTime start, OffsetDateTime end) {
		ResponseEntity<List> response = this.rest.get()
			.uri("https://calendar.spring.io/releases?start=" + start + "&end=" + end)
			.retrieve()
			.toEntity(List.class);
		List<Map<String, String>> body = response.getBody();
		Map<String, List<Release>> releasesByLibrary = new LinkedCaseInsensitiveMap<>();
		body.stream()
			.map(this::asRelease)
			.filter(Objects::nonNull)
			.forEach((release) -> releasesByLibrary.computeIfAbsent(release.getLibraryName(), (l) -> new ArrayList<>())
				.add(release));
		return releasesByLibrary;
	}

	private Release asRelease(Map<String, String> entry) {
		LocalDate due = LocalDate.parse(entry.get("start"));
		String title = entry.get("title");
		Matcher matcher = this.libraryAndVersion.matcher(title);
		if (!matcher.matches()) {
			return null;
		}
		String library = matcher.group(1);
		String version = matcher.group(2);
		return new Release(library, DependencyVersion.parse(version), due);
	}

	static class Release {

		private final String libraryName;

		private final DependencyVersion version;

		private final LocalDate dueOn;

		Release(String libraryName, DependencyVersion version, LocalDate dueOn) {
			this.libraryName = libraryName;
			this.version = version;
			this.dueOn = dueOn;
		}

		String getLibraryName() {
			return this.libraryName;
		}

		DependencyVersion getVersion() {
			return this.version;
		}

		LocalDate getDueOn() {
			return this.dueOn;
		}

	}

}
