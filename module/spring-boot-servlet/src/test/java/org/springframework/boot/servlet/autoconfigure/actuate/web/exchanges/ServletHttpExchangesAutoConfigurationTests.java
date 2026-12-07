/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.servlet.autoconfigure.actuate.web.exchanges;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.Include;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.servlet.actuate.web.exchanges.HttpExchangesFilter;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ServletHttpExchangesAutoConfiguration}.
 *
 * @author Andy Wilkinson
 */
class ServletHttpExchangesAutoConfigurationTests {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ServletHttpExchangesAutoConfiguration.class));

	@Test
	void whenRecordingIsDisabledThenFilterIsNotCreated() {
		this.contextRunner.withBean(InMemoryHttpExchangeRepository.class)
			.withPropertyValues("management.httpexchanges.recording.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(HttpExchangesFilter.class));
	}

	@Test
	void whenNoRepositoryIsDefinedThenFilterIsNotCreated() {
		this.contextRunner.run((context) -> assertThat(context).doesNotHaveBean(HttpExchangesFilter.class));
	}

	@Test
	void filterIsCreated() {
		this.contextRunner.withBean(InMemoryHttpExchangeRepository.class)
			.run((context) -> assertThat(context).hasSingleBean(HttpExchangesFilter.class));
	}

	@Test
	void usesUserProvidedWebFilter() {
		InMemoryHttpExchangeRepository repository = new InMemoryHttpExchangeRepository();
		this.contextRunner.withBean(InMemoryHttpExchangeRepository.class, () -> repository)
			.withBean(CustomHttpExchangesFilter.class,
					() -> new CustomHttpExchangesFilter(repository, EnumSet.allOf(Include.class)))
			.run((context) -> {
				assertThat(context).hasSingleBean(HttpExchangesFilter.class);
				assertThat(context.getBean(HttpExchangesFilter.class)).isInstanceOf(CustomHttpExchangesFilter.class);
			});
	}

	private static final class CustomHttpExchangesFilter extends HttpExchangesFilter {

		private CustomHttpExchangesFilter(HttpExchangeRepository repository, Set<Include> includes) {
			super(repository, includes);
		}

	}

}
