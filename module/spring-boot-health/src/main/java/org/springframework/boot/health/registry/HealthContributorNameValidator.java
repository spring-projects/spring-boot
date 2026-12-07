/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.registry;

/**
 * Interface that can be used to validate names before they are added to a health
 * contributor registry.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
@FunctionalInterface
public interface HealthContributorNameValidator {

	/**
	 * Validate the contributor name.
	 * @param name the name to validate
	 * @throws IllegalStateException on an invalid name
	 */
	void validate(String name) throws IllegalStateException;

}
