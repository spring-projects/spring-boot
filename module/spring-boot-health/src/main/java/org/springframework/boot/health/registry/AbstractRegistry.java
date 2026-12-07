/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.registry;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * Internal base class for health registries.
 *
 * @param <C> the contributor type
 * @param <E> the entry type
 * @author Phillip Webb
 */
abstract class AbstractRegistry<C, E> {

	private final Collection<HealthContributorNameValidator> nameValidators;

	private final BiFunction<String, C, E> entryAdapter;

	private volatile Map<String, C> contributors;

	private final Object monitor = new Object();

	AbstractRegistry(BiFunction<String, C, E> entryAdapter,
			@Nullable Collection<? extends HealthContributorNameValidator> nameValidators,
			@Nullable Consumer<BiConsumer<String, C>> initialRegistrations) {
		this.nameValidators = (nameValidators != null) ? List.copyOf(nameValidators) : Collections.emptyList();
		this.entryAdapter = entryAdapter;
		Map<String, C> contributors = new LinkedHashMap<>();
		if (initialRegistrations != null) {
			initialRegistrations.accept((name, contributor) -> registerContributor(contributors, name, contributor));
		}
		this.contributors = Collections.unmodifiableMap(contributors);
	}

	void registerContributor(String name, C contributor) {
		synchronized (this.monitor) {
			Map<String, C> contributors = new LinkedHashMap<>(this.contributors);
			registerContributor(contributors, name, contributor);
			this.contributors = Collections.unmodifiableMap(contributors);
		}
	}

	private void registerContributor(Map<String, C> contributors, String name, C contributor) {
		Assert.hasText(name, "'name' must not be empty");
		Assert.notNull(contributor, "'contributor' must not be null");
		verifyName(name, contributor);
		Assert.state(!contributors.containsKey(name),
				() -> "A contributor named \"" + name + "\" has already been registered");
		contributors.put(name, contributor);
	}

	@Nullable C unregisterContributor(String name) {
		Assert.notNull(name, "'name' must not be null");
		synchronized (this.monitor) {
			C unregistered = this.contributors.get(name);
			if (unregistered != null) {
				Map<String, C> contributors = new LinkedHashMap<>(this.contributors);
				contributors.remove(name);
				this.contributors = Collections.unmodifiableMap(contributors);
			}
			return unregistered;
		}
	}

	@Nullable C getContributor(String name) {
		return this.contributors.get(name);
	}

	Stream<E> stream() {
		return this.contributors.entrySet()
			.stream()
			.map((entry) -> this.entryAdapter.apply(entry.getKey(), entry.getValue()));
	}

	private void verifyName(String name, C contributor) {
		Assert.state(StringUtils.hasText(name),
				() -> "Name for contributor '%s' must not be empty".formatted(contributor));
		if (!CollectionUtils.isEmpty(this.nameValidators)) {
			this.nameValidators.forEach((nameValidator) -> nameValidator.validate(name));
		}
	}

}
