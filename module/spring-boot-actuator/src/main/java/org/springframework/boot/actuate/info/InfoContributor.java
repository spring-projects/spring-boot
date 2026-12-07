/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.info;

/**
 * Contributes additional info details.
 *
 * @author Stephane Nicoll
 * @since 1.4.0
 */
@FunctionalInterface
public interface InfoContributor {

	/**
	 * Contributes additional details using the specified {@link Info.Builder Builder}.
	 * @param builder the builder to use
	 */
	void contribute(Info.Builder builder);

}
