/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.micrometer.metrics.autoconfigure.export.graphite;

import io.micrometer.graphite.GraphiteConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link GraphiteProperties}.
 *
 * @author Stephane Nicoll
 */
class GraphitePropertiesTests {

	@Test
	void defaultValuesAreConsistent() {
		GraphiteProperties properties = new GraphiteProperties();
		GraphiteConfig config = GraphiteConfig.DEFAULT;
		assertThat(properties.isEnabled()).isEqualTo(config.enabled());
		assertThat(properties.getStep()).isEqualTo(config.step());
		assertThat(properties.getRateUnits()).isEqualTo(config.rateUnits());
		assertThat(properties.getDurationUnits()).isEqualTo(config.durationUnits());
		assertThat(properties.getHost()).isEqualTo(config.host());
		assertThat(properties.getPort()).isEqualTo(config.port());
		assertThat(properties.getProtocol()).isEqualTo(config.protocol());
		assertThat(properties.getGraphiteTagsEnabled()).isEqualTo(config.graphiteTagsEnabled());
		assertThat(properties.getTagsAsPrefix()).isEqualTo(config.tagsAsPrefix());
	}

	@Test
	void graphiteTagsAreDisabledIfTagsAsPrefixIsSet() {
		GraphiteProperties properties = new GraphiteProperties();
		properties.setTagsAsPrefix(new String[] { "app" });
		assertThat(properties.getGraphiteTagsEnabled()).isFalse();
	}

	@Test
	void graphiteTagsCanBeEnabledEvenIfTagsAsPrefixIsSet() {
		GraphiteProperties properties = new GraphiteProperties();
		properties.setGraphiteTagsEnabled(true);
		properties.setTagsAsPrefix(new String[] { "app" });
		assertThat(properties.getGraphiteTagsEnabled()).isTrue();
	}

}
