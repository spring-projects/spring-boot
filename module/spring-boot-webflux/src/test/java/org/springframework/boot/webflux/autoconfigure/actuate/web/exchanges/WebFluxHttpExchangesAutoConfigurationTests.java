/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.webflux.autoconfigure.actuate.web.exchanges;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.Include;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.webflux.actuate.web.exchanges.HttpExchangesWebFilter;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link WebFluxHttpExchangesAutoConfiguration}.
 *
 * @author Andy Wilkinson
 * @author Madhura Bhave
 */
class WebFluxHttpExchangesAutoConfigurationTests {

	private final ReactiveWebApplicationContextRunner contextRunner = new ReactiveWebApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(WebFluxHttpExchangesAutoConfiguration.class));

	@Test
	void whenRecordingIsDisabledThenFilterIsNotCreated() {
		this.contextRunner.withBean(InMemoryHttpExchangeRepository.class)
			.withPropertyValues("management.httpexchanges.recording.enabled=false")
			.run((context) -> assertThat(context).doesNotHaveBean(HttpExchangesWebFilter.class));
	}

	@Test
	void whenNoRepositoryIsDefinedThenFilterIsNotCreated() {
		this.contextRunner.run((context) -> assertThat(context).doesNotHaveBean(HttpExchangesWebFilter.class));
	}

	@Test
	void filterIsCreated() {
		this.contextRunner.withBean(InMemoryHttpExchangeRepository.class)
			.run((context) -> assertThat(context).hasSingleBean(HttpExchangesWebFilter.class));
	}

	@Test
	void usesUserProvidedWebFilter() {
		InMemoryHttpExchangeRepository repository = new InMemoryHttpExchangeRepository();
		this.contextRunner.withBean(InMemoryHttpExchangeRepository.class, () -> repository)
			.withBean(CustomHttpExchangesWebFilter.class,
					() -> new CustomHttpExchangesWebFilter(repository, EnumSet.allOf(Include.class)))
			.run((context) -> {
				assertThat(context).hasSingleBean(HttpExchangesWebFilter.class);
				assertThat(context.getBean(HttpExchangesWebFilter.class))
					.isInstanceOf(CustomHttpExchangesWebFilter.class);
			});
	}

	private static final class CustomHttpExchangesWebFilter extends HttpExchangesWebFilter {

		private CustomHttpExchangesWebFilter(HttpExchangeRepository repository, Set<Include> includes) {
			super(repository, includes);
		}

	}

}
