/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.net.protocol.jar;

import java.net.URL;
import java.util.Objects;

/**
 * A fast cache key for a jar file {@link URL} that doesn't trigger DNS lookups.
 *
 * @author Phillip Webb
 */
final class JarFileUrlKey {

	private final String protocol;

	private final String host;

	private final int port;

	private final String file;

	private final boolean runtimeRef;

	JarFileUrlKey(URL url) {
		this.protocol = url.getProtocol();
		this.host = url.getHost();
		this.port = (url.getPort() != -1) ? url.getPort() : url.getDefaultPort();
		this.file = url.getFile();
		this.runtimeRef = "runtime".equals(url.getRef());
	}

	JarFileUrlKey(String protocol, String host, int port, String file, boolean runtimeRef) {
		this.protocol = protocol;
		this.host = host;
		this.port = port;
		this.file = file;
		this.runtimeRef = runtimeRef;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		JarFileUrlKey other = (JarFileUrlKey) obj;
		// We check file first as case sensitive and the most likely item to be different
		return Objects.equals(this.file, other.file) && equalsIgnoringCase(this.protocol, other.protocol)
				&& equalsIgnoringCase(this.host, other.host) && (this.port == other.port)
				&& (this.runtimeRef == other.runtimeRef);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(this.file);
	}

	private boolean equalsIgnoringCase(String s1, String s2) {
		return (s1 == s2) || (s1 != null && s1.equalsIgnoreCase(s2));
	}

}
