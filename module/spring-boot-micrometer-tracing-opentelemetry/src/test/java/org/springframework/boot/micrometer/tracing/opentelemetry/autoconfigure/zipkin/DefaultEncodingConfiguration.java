/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.tracing.opentelemetry.autoconfigure.zipkin;

import zipkin2.reporter.Encoding;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.zipkin.autoconfigure.ZipkinAutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Configures the bean {@linkplain ZipkinAutoConfiguration} would from properties.
 */
@TestConfiguration(proxyBeanMethods = false)
class DefaultEncodingConfiguration {

	@Bean
	@ConditionalOnMissingBean
	Encoding zipkinReporterEncoding() {
		return Encoding.JSON;
	}

}
