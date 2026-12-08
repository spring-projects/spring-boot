/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.TypeFactory;

import org.springframework.boot.build.bom.Library;
import org.springframework.boot.build.bom.bomr.github.GitHub;
import org.springframework.boot.build.bom.bomr.version.DependencyVersion;

/**
 * The versions of the projects that are part of a release train, retrieved from
 * <a href="https://github.com/spring-io/release-train">spring-io/release-train</a>.
 *
 * @author Andy Wilkinson
 * @author Stephane Nicoll
 */
public class ReleaseTrain {

	private final String name;

	private final Map<String, SortedSet<DependencyVersion>> versions;

	ReleaseTrain(GitHub gitHub, String name) {
		this.name = name;
		this.versions = parseVersions(getRawVersions(gitHub, name));
	}

	private static Map<String, List<String>> getRawVersions(GitHub gitHub, String releaseTrain) {
		String content = gitHub.getRepository("spring-io", "release-train")
			.getContent("release-versions.json", releaseTrain);
		TypeFactory typeFactory = TypeFactory.createDefaultInstance();
		return JsonMapper.shared()
			.readerFor(typeFactory.constructMapLikeType(TreeMap.class, typeFactory.constructType(String.class),
					typeFactory.constructCollectionLikeType(ArrayList.class, String.class)))
			.readValue(content);
	}

	private static Map<String, SortedSet<DependencyVersion>> parseVersions(Map<String, List<String>> rawVersions) {
		Map<String, SortedSet<DependencyVersion>> parsedVersions = new TreeMap<>();
		rawVersions.forEach((project, versions) -> parsedVersions.put(project,
				new TreeSet<>(versions.stream().map(DependencyVersion::parse).collect(Collectors.toSet()))));
		return parsedVersions;
	}

	/**
	 * Return the name of the release train.
	 * @return the name
	 */
	public String getName() {
		return this.name;
	}

	/**
	 * Return the versions of the specified library that are part of the release train.
	 * @param library the library
	 * @return the versions of the library in the release train
	 */
	public SortedSet<DependencyVersion> getVersions(Library library) {
		if (!library.isFirstParty()) {
			return Collections.emptySortedSet();
		}
		return this.versions.getOrDefault(library.getFirstParty().getReleaseTrainId(), Collections.emptySortedSet());
	}

}
