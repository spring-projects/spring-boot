/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.buildpack.platform.docker;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link LogUpdateEvent}.
 *
 * @author Phillip Webb
 */
class LogUpdateEventTests {

	@Test
	void readAllWhenSimpleStreamReturnsEvents() throws Exception {
		List<LogUpdateEvent> events = readAll("log-update-event.stream");
		assertThat(events).hasSize(7);
		assertThat(events.get(0))
			.hasToString("Analyzing image '307c032c4ceaa6330b6c02af945a1fe56a8c3c27c28268574b217c1d38b093cf'");
		assertThat(events.get(1))
			.hasToString("Writing metadata for uncached layer 'org.cloudfoundry.openjdk:openjdk-jre'");
		assertThat(events.get(2))
			.hasToString("Using cached launch layer 'org.cloudfoundry.jvmapplication:executable-jar'");
	}

	@Test
	void readAllWhenAnsiStreamReturnsEvents() throws Exception {
		List<LogUpdateEvent> events = readAll("log-update-event-ansi.stream");
		assertThat(events).hasSize(20);
		assertThat(events.get(0).toString()).isEmpty();
		assertThat(events.get(1)).hasToString("Cloud Foundry OpenJDK Buildpack v1.0.64");
		assertThat(events.get(2)).hasToString("  OpenJDK JRE 11.0.5: Reusing cached layer");
	}

	@Test
	void readSucceedsWhenStreamTypeIsInvalid() throws IOException {
		List<LogUpdateEvent> events = readAll("log-update-event-invalid-stream-type.stream");
		assertThat(events).hasSize(1);
		assertThat(events.get(0)).hasToString("Stream type is out of bounds. Must be >= 0 and < 3, but was 3");
	}

	@Test
	void readAllWhenPayloadSizeExceedsIntMaxReturnsErrorEvent() throws IOException {
		// Docker multiplexed stream header: 1 byte stream type (1=STDOUT),
		// 3 padding bytes, 4 bytes big-endian size (0xFFFFFFFF = 4294967295)
		byte[] header = { 1, 0, 0, 0, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
		List<LogUpdateEvent> events = new ArrayList<>();
		try (InputStream inputStream = new ByteArrayInputStream(header)) {
			LogUpdateEvent.readAll(inputStream, events::add);
		}
		assertThat(events).hasSize(1);
		assertThat(events.get(0)).hasToString("Log update event data is too large (4294967295 bytes)");
	}

	private List<LogUpdateEvent> readAll(String name) throws IOException {
		List<LogUpdateEvent> events = new ArrayList<>();
		try (InputStream inputStream = getClass().getResourceAsStream(name)) {
			LogUpdateEvent.readAll(inputStream, events::add);
		}
		return events;
	}

}
