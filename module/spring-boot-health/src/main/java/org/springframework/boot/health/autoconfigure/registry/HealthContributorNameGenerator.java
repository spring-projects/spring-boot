/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.autoconfigure.registry;

import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Strategy used to create health contributor names from bean names.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
@FunctionalInterface
public interface HealthContributorNameGenerator {

	/**
	 * Generate the health contributor name for the given bean name.
	 * @param beanName the bean name
	 * @return the health contributor name
	 */
	String generateContributorName(String beanName);

	/**
	 * Return a registrar that can be used to register the given contributor beans with a
	 * generated name.
	 * @param <C> the contributor type
	 * @param contributorBeans the contributor beans
	 * @return a registrar
	 */
	default <C> Consumer<BiConsumer<String, C>> registrar(Map<String, C> contributorBeans) {
		return (initialRegistrations) -> {
			contributorBeans.forEach((beanName, contributorBean) -> {
				String contributorName = generateContributorName(beanName);
				try {
					initialRegistrations.accept(contributorName, contributorBean);
				}
				catch (RuntimeException ex) {
					throw new IllegalStateException(
							"Unable to register contributor named '%s' of type %s from bean '%s': %s"
								.formatted(contributorName, contributorBean.getClass(), beanName, ex.getMessage()),
							ex);
				}
			});
		};
	}

	/**
	 * Return a {@link HealthContributorNameGenerator} that uses the unchanged bean name
	 * as the health contributor name.
	 * @return a new {@link HealthContributorNameGenerator} instance
	 */
	static HealthContributorNameGenerator unchanged() {
		return (beanName) -> beanName;
	}

	/**
	 * Return a {@link HealthContributorNameGenerator} that removes standard suffixes.
	 * @return a new {@link HealthContributorNameGenerator} instance
	 */
	static HealthContributorNameGenerator withoutStandardSuffixes() {
		return withoutSuffixes("healthindicator", "healthcontributor");
	}

	/**
	 * Return a {@link HealthContributorNameGenerator} that removes the given suffixes.
	 * @param suffixes the suffixes to remove (not case sensitive)
	 * @return a new {@link HealthContributorNameGenerator} instance
	 */
	static HealthContributorNameGenerator withoutSuffixes(String... suffixes) {
		return (beanName) -> {
			for (String suffix : suffixes) {
				if (beanName != null && beanName.toLowerCase(Locale.ENGLISH).endsWith(suffix)) {
					return beanName.substring(0, beanName.length() - suffix.length());
				}
			}
			return beanName;
		};
	}

}
