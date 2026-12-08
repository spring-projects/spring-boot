/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr.version;

import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

/**
 * A fallback {@link DependencyVersion} to handle versions with four or five components
 * that cannot be handled by {@link ArtifactVersion} because the fourth component is
 * numeric.
 *
 * @author Andy Wilkinson
 * @author Moritz Halbritter
 */
final class MultipleComponentsDependencyVersion extends ArtifactVersionDependencyVersion {

	private static final String SNAPSHOT_SUFFIX = "-SNAPSHOT";

	private final String original;

	private MultipleComponentsDependencyVersion(ArtifactVersion artifactVersion, String original) {
		super(artifactVersion, new ComparableVersion(original));
		this.original = original;
	}

	@Override
	protected boolean isSnapshot() {
		return this.original.endsWith(SNAPSHOT_SUFFIX);
	}

	@Override
	protected String getReleaseVersion() {
		return (isSnapshot()) ? this.original.substring(0, this.original.length() - SNAPSHOT_SUFFIX.length())
				: this.original;
	}

	@Override
	public String toString() {
		return this.original;
	}

	static MultipleComponentsDependencyVersion parse(String input) {
		String[] components = input.split("\\.");
		if (components.length == 4 || components.length == 5) {
			ArtifactVersion artifactVersion = new DefaultArtifactVersion(
					components[0] + "." + components[1] + "." + components[2]);
			if (artifactVersion.getQualifier() != null && artifactVersion.getQualifier().equals(input)) {
				return null;
			}
			return new MultipleComponentsDependencyVersion(artifactVersion, input);
		}
		return null;
	}

}
