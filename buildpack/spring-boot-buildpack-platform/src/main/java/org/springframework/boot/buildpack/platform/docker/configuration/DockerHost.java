/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker.configuration;

import org.jspecify.annotations.Nullable;

/**
 * Docker host connection options.
 *
 * @author Scott Frederick
 * @since 2.4.0
 */
public class DockerHost {

	private final @Nullable String address;

	private final boolean secure;

	private final @Nullable String certificatePath;

	public DockerHost(@Nullable String address) {
		this(address, false, null);
	}

	public DockerHost(@Nullable String address, boolean secure, @Nullable String certificatePath) {
		this.address = address;
		this.secure = secure;
		this.certificatePath = certificatePath;
	}

	public @Nullable String getAddress() {
		return this.address;
	}

	public boolean isSecure() {
		return this.secure;
	}

	public @Nullable String getCertificatePath() {
		return this.certificatePath;
	}

}
