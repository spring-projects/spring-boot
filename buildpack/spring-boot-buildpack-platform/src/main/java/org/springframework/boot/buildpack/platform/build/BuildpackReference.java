/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.build;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.jspecify.annotations.Nullable;

import org.springframework.util.Assert;

/**
 * An opaque reference to a {@link Buildpack}.
 *
 * @author Phillip Webb
 * @author Scott Frederick
 * @since 2.5.0
 * @see BuildpackResolver
 */
public final class BuildpackReference {

	private final String value;

	private BuildpackReference(String value) {
		this.value = value;
	}

	boolean hasPrefix(String prefix) {
		return this.value.startsWith(prefix);
	}

	@Nullable String getSubReference(String prefix) {
		return this.value.startsWith(prefix) ? this.value.substring(prefix.length()) : null;
	}

	@Nullable Path asPath() {
		try {
			URL url = new URL(this.value);
			if (url.getProtocol().equals("file")) {
				return Paths.get(url.toURI());
			}
			return null;
		}
		catch (MalformedURLException | URISyntaxException ex) {
			// not a URL, fall through to attempting to find a plain file path
		}
		try {
			return Paths.get(this.value);
		}
		catch (Exception ex) {
			return null;
		}
	}

	@Override
	public boolean equals(@Nullable Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		return this.value.equals(((BuildpackReference) obj).value);
	}

	@Override
	public int hashCode() {
		return this.value.hashCode();
	}

	@Override
	public String toString() {
		return this.value;
	}

	/**
	 * Create a new {@link BuildpackReference} from the given value.
	 * @param value the value to use
	 * @return a new {@link BuildpackReference}
	 */
	public static BuildpackReference of(String value) {
		Assert.hasText(value, "'value' must not be empty");
		return new BuildpackReference(value);
	}

}
