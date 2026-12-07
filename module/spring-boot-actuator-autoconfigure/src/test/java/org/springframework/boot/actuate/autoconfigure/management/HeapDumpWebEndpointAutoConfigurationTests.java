/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.management;

import org.junit.jupiter.api.Test;

import org.springframework.boot.actuate.management.HeapDumpWebEndpoint;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link HeapDumpWebEndpointAutoConfiguration}.
 *
 * @author Phillip Webb
 */
class HeapDumpWebEndpointAutoConfigurationTests {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
		.withPropertyValues("management.endpoints.web.exposure.include:*")
		.withUserConfiguration(HeapDumpWebEndpointAutoConfiguration.class);

	@Test
	void runShouldCreateIndicator() {
		this.contextRunner.withPropertyValues("management.endpoint.heapdump.access:UNRESTRICTED")
			.run((context) -> assertThat(context).hasSingleBean(HeapDumpWebEndpoint.class));
	}

	@Test
	void runWhenDisabledShouldNotCreateIndicator() {
		this.contextRunner.run((context) -> assertThat(context).doesNotHaveBean(HeapDumpWebEndpoint.class));
	}

}
