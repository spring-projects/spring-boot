/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.bom.bomr;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import org.springframework.boot.build.bom.bomr.ReleaseSchedule.Release;
import org.springframework.boot.build.properties.BuildType;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Tests for {@link ReleaseSchedule}.
 *
 * @author Andy Wilkinson
 */
class ReleaseScheduleTests {

	private final RestClient.Builder restBuilder = RestClient.builder();

	private final MockRestServiceServer server = MockRestServiceServer.bindTo(this.restBuilder).build();

	@Test
	void openSourceReleasesBetween() {
		this.server
			.expect(requestTo("https://calendar.spring.io/releases?start=2026-02-03T00:00Z&end=2026-02-19T23:59Z"))
			.andRespond(withSuccess(new ClassPathResource("releases.json"), MediaType.APPLICATION_JSON));
		Map<String, List<Release>> releases = new ReleaseSchedule(BuildType.OPEN_SOURCE, this.restBuilder.build())
			.releasesBetween(OffsetDateTime.parse("2026-02-03T00:00Z"), OffsetDateTime.parse("2026-02-19T23:59Z"));
		assertThat(releases).hasSize(20);
		assertThat(releases.get("Spring Framework")).hasSize(2);
		assertThat(releases.get("Spring Boot")).hasSize(3);
		assertThat(releases.get("spring graphql")).hasSize(1);
	}

	@Test
	void commercialReleasesBetween() {
		this.server
			.expect(requestTo("https://calendar.spring.io/releases?start=2026-02-03T00:00Z&end=2026-02-19T23:59Z"))
			.andRespond(withSuccess(new ClassPathResource("releases.json"), MediaType.APPLICATION_JSON));
		Map<String, List<Release>> releases = new ReleaseSchedule(BuildType.COMMERCIAL, this.restBuilder.build())
			.releasesBetween(OffsetDateTime.parse("2026-02-03T00:00Z"), OffsetDateTime.parse("2026-02-19T23:59Z"));
		assertThat(releases).hasSize(22);
		assertThat(releases.get("Spring Framework")).hasSize(4);
		assertThat(releases.get("Spring Boot")).hasSize(6);
		assertThat(releases.get("spring graphql")).hasSize(2);
	}

}
