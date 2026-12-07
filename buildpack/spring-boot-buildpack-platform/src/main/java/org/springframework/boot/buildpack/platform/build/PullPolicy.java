/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.build;

/**
 * Image pull policy.
 *
 * @author Andrey Shlykov
 * @since 2.4.0
 */
public enum PullPolicy {

	/**
	 * Always pull the image from the registry.
	 */
	ALWAYS,

	/**
	 * Never pull the image from the registry.
	 */
	NEVER,

	/**
	 * Pull the image from the registry only if it does not exist locally.
	 */
	IF_NOT_PRESENT

}
