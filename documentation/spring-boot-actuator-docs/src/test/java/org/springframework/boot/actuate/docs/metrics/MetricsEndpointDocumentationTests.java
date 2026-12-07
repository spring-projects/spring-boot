/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.docs.metrics;

import io.micrometer.core.instrument.Statistic;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.docs.MockMvcEndpointDocumentationTests;
import org.springframework.boot.micrometer.metrics.actuate.endpoint.MetricsEndpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;

/**
 * Tests for generating documentation describing the {@link MetricsEndpoint}.
 *
 * @author Andy Wilkinson
 */
class MetricsEndpointDocumentationTests extends MockMvcEndpointDocumentationTests {

	@Test
	void metricNames() {
		assertThat(this.mvc.get().uri("/actuator/metrics")).hasStatusOk()
			.apply(document("metrics/names",
					responseFields(fieldWithPath("names").description("Names of the known metrics."))));
	}

	@Test
	void metric() {
		assertThat(this.mvc.get().uri("/actuator/metrics/jvm.memory.max")).hasStatusOk()
			.apply(document("metrics/metric",
					responseFields(fieldWithPath("name").description("Name of the metric"),
							fieldWithPath("description").description("Description of the metric"),
							fieldWithPath("baseUnit").description("Base unit of the metric"),
							fieldWithPath("measurements").description("Measurements of the metric"),
							fieldWithPath("measurements[].statistic").description(
									"Statistic of the measurement. (" + describeEnumValues(Statistic.class) + ")."),
							fieldWithPath("measurements[].value").description("Value of the measurement."),
							fieldWithPath("availableTags").description("Tags that are available for drill-down."),
							fieldWithPath("availableTags[].tag").description("Name of the tag."),
							fieldWithPath("availableTags[].values").description("Possible values of the tag."))));
	}

	@Test
	void metricWithTags() {
		assertThat(this.mvc.get()
			.uri("/actuator/metrics/jvm.memory.max")
			.param("tag", "area:nonheap")
			.param("tag", "id:Compressed Class Space")).hasStatusOk()
			.apply(document("metrics/metric-with-tags", queryParameters(
					parameterWithName("tag").description("A tag to use for drill-down in the form `name:value`."))));
	}

	@Configuration(proxyBeanMethods = false)
	static class TestConfiguration {

		@Bean
		MetricsEndpoint endpoint() {
			SimpleMeterRegistry registry = new SimpleMeterRegistry();
			new JvmMemoryMetrics().bindTo(registry);
			return new MetricsEndpoint(registry);
		}

	}

}
