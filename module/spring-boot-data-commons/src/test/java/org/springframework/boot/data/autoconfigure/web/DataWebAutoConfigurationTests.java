/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.autoconfigure.web;

import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.web.SortHandlerMethodArgumentResolver;
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode;
import org.springframework.data.web.config.SpringDataWebSettings;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link DataWebAutoConfiguration}.
 *
 * @author Andy Wilkinson
 * @author Vedran Pavic
 * @author Stephane Nicoll
 * @author Yanming Zhou
 */
class DataWebAutoConfigurationTests {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(DataWebAutoConfiguration.class));

	@Test
	void webSupportIsAutoConfiguredInWebApplicationContexts() {
		this.contextRunner
			.run((context) -> assertThat(context).hasSingleBean(PageableHandlerMethodArgumentResolver.class));
	}

	@Test
	void autoConfigurationBacksOffInNonWebApplicationContexts() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(DataWebAutoConfiguration.class))
			.run((context) -> assertThat(context).doesNotHaveBean(PageableHandlerMethodArgumentResolver.class));
	}

	@Test
	void customizePageable() {
		this.contextRunner
			.withPropertyValues("spring.data.web.pageable.page-parameter=p",
					"spring.data.web.pageable.size-parameter=s", "spring.data.web.pageable.default-page-size=10",
					"spring.data.web.pageable.prefix=abc", "spring.data.web.pageable.qualifier-delimiter=__",
					"spring.data.web.pageable.max-page-size=100", "spring.data.web.pageable.serialization-mode=VIA_DTO",
					"spring.data.web.pageable.one-indexed-parameters=true")
			.run((context) -> {
				PageableHandlerMethodArgumentResolver argumentResolver = context
					.getBean(PageableHandlerMethodArgumentResolver.class);
				SpringDataWebSettings springDataWebSettings = context.getBean(SpringDataWebSettings.class);
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("pageParameterName", "p");
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("sizeParameterName", "s");
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("oneIndexedParameters", true);
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("prefix", "abc");
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("qualifierDelimiter", "__");
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("fallbackPageable", PageRequest.of(0, 10));
				assertThat(argumentResolver).hasFieldOrPropertyWithValue("maxPageSize", 100);
				assertThat(springDataWebSettings.pageSerializationMode()).isEqualTo(PageSerializationMode.VIA_DTO);
			});
	}

	@Test
	void defaultPageable() {
		this.contextRunner.run((context) -> {
			DataWebProperties.Pageable properties = new DataWebProperties().getPageable();
			PageableHandlerMethodArgumentResolver argumentResolver = context
				.getBean(PageableHandlerMethodArgumentResolver.class);
			SpringDataWebSettings springDataWebSettings = context.getBean(SpringDataWebSettings.class);
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("pageParameterName",
					properties.getPageParameter());
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("sizeParameterName",
					properties.getSizeParameter());
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("oneIndexedParameters",
					properties.isOneIndexedParameters());
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("prefix", properties.getPrefix());
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("qualifierDelimiter",
					properties.getQualifierDelimiter());
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("fallbackPageable",
					PageRequest.of(0, properties.getDefaultPageSize()));
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("maxPageSize", properties.getMaxPageSize());
			assertThat(springDataWebSettings.pageSerializationMode()).isEqualTo(properties.getSerializationMode());
		});
	}

	@Test
	void customizeSort() {
		this.contextRunner.withPropertyValues("spring.data.web.sort.sort-parameter=s").run((context) -> {
			SortHandlerMethodArgumentResolver argumentResolver = context
				.getBean(SortHandlerMethodArgumentResolver.class);
			assertThat(argumentResolver).hasFieldOrPropertyWithValue("sortParameter", "s");
		});
	}

	@Test
	void customizePageSerializationModeViaConfigProps() {
		this.contextRunner.withPropertyValues("spring.data.web.pageable.serialization-mode=VIA_DTO").run((context) -> {
			SpringDataWebSettings springDataWebSettings = context.getBean(SpringDataWebSettings.class);
			assertThat(springDataWebSettings.pageSerializationMode()).isEqualTo(PageSerializationMode.VIA_DTO);
		});
	}

	@Test
	void customizePageSerializationModeViaCustomBean() {
		this.contextRunner
			.withBean("customSpringDataWebSettings", SpringDataWebSettings.class,
					() -> new SpringDataWebSettings(PageSerializationMode.VIA_DTO))
			.run((context) -> {
				assertThat(context).doesNotHaveBean("springDataWebSettings");
				SpringDataWebSettings springDataWebSettings = context.getBean(SpringDataWebSettings.class);
				assertThat(springDataWebSettings.pageSerializationMode()).isEqualTo(PageSerializationMode.VIA_DTO);
			});
	}

}
