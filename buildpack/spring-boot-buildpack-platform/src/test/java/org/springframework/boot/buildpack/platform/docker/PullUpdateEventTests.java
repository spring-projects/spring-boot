/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker;

import org.junit.jupiter.api.Test;

import org.springframework.boot.buildpack.platform.docker.ProgressUpdateEvent.ProgressDetail;
import org.springframework.boot.buildpack.platform.json.AbstractJsonTests;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link PullImageUpdateEvent}.
 *
 * @author Phillip Webb
 */
class PullUpdateEventTests extends AbstractJsonTests {

	@Test
	@SuppressWarnings("removal")
	void readValueWhenFullDeserializesJson() throws Exception {
		PullImageUpdateEvent event = getJsonMapper().readValue(getContent("pull-update-full.json"),
				PullImageUpdateEvent.class);
		assertThat(event.getId()).isEqualTo("4f4fb700ef54");
		assertThat(event.getStatus()).isEqualTo("Extracting");
		ProgressDetail progressDetail = event.getProgressDetail();
		assertThat(progressDetail).isNotNull();
		assertThat(progressDetail.asPercentage()).isEqualTo(50);
		assertThat(event.getProgress()).isEqualTo("[==================================================>]      32B/32B");
	}

	@Test
	void readValueWhenMinimalDeserializesJson() throws Exception {
		PullImageUpdateEvent event = getJsonMapper().readValue(getContent("pull-update-minimal.json"),
				PullImageUpdateEvent.class);
		assertThat(event.getId()).isNull();
		assertThat(event.getStatus()).isEqualTo("Status: Downloaded newer image for paketo-buildpacks/cnb:base");
		assertThat(event.getProgressDetail()).isNull();
		assertThat(event.getProgress()).isNull();
	}

	@Test
	void readValueWhenEmptyDetailsDeserializesJson() throws Exception {
		PullImageUpdateEvent event = getJsonMapper().readValue(getContent("pull-with-empty-details.json"),
				PullImageUpdateEvent.class);
		assertThat(event.getId()).isEqualTo("d837a2a1365e");
		assertThat(event.getStatus()).isEqualTo("Pulling fs layer");
		assertThat(event.getProgressDetail()).isNull();
		assertThat(event.getProgress()).isNull();
	}

}
