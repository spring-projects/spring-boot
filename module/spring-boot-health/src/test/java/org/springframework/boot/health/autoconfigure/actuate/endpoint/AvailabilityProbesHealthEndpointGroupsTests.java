/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.health.autoconfigure.actuate.endpoint;

import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.health.actuate.endpoint.AdditionalHealthEndpointPath;
import org.springframework.boot.health.actuate.endpoint.HealthEndpointGroup;
import org.springframework.boot.health.actuate.endpoint.HealthEndpointGroups;
import org.springframework.boot.health.actuate.endpoint.HttpCodeStatusMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link AvailabilityProbesHealthEndpointGroups}.
 *
 * @author Phillip Webb
 * @author Madhura Bhave
 */
class AvailabilityProbesHealthEndpointGroupsTests {

	private HealthEndpointGroups delegate;

	private HealthEndpointGroup group;

	@BeforeEach
	void setup() {
		this.delegate = mock(HealthEndpointGroups.class);
		this.group = mock(HealthEndpointGroup.class);
	}

	@Test
	@SuppressWarnings("NullAway") // Test null check
	void createWhenGroupsIsNullThrowsException() {
		assertThatIllegalArgumentException().isThrownBy(() -> new AvailabilityProbesHealthEndpointGroups(null, false))
			.withMessage("'groups' must not be null");
	}

	@Test
	void getPrimaryDelegatesToGroups() {
		given(this.delegate.getPrimary()).willReturn(this.group);
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		assertThat(availabilityProbes.getPrimary()).isEqualTo(this.group);
	}

	@Test
	void getNamesIncludesAvailabilityProbeGroups() {
		given(this.delegate.getNames()).willReturn(Collections.singleton("test"));
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		assertThat(availabilityProbes.getNames()).containsExactly("test", "liveness", "readiness");
	}

	@Test
	void getWhenProbeInDelegateReturnsOriginalGroup() {
		HealthEndpointGroup group = mock(HealthEndpointGroup.class);
		HttpCodeStatusMapper mapper = mock(HttpCodeStatusMapper.class);
		given(group.getHttpCodeStatusMapper()).willReturn(mapper);
		given(this.delegate.get("liveness")).willReturn(group);
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		assertThat(availabilityProbes.get("liveness")).isEqualTo(group);
		assertThat(group.getHttpCodeStatusMapper()).isEqualTo(mapper);
	}

	@Test
	void getWhenProbeInDelegateAndExistingAdditionalPathReturnsOriginalGroup() {
		HealthEndpointGroup group = mock(HealthEndpointGroup.class);
		given(group.getAdditionalPath()).willReturn(AdditionalHealthEndpointPath.from("server:test"));
		given(this.delegate.get("liveness")).willReturn(group);
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, true);
		HealthEndpointGroup liveness = availabilityProbes.get("liveness");
		assertThat(liveness).isNotNull();
		assertThat(liveness).isEqualTo(group);
		AdditionalHealthEndpointPath additionalPath = liveness.getAdditionalPath();
		assertThat(additionalPath).isNotNull();
		assertThat(additionalPath.getValue()).isEqualTo("test");
	}

	@Test
	void getWhenProbeInDelegateAndAdditionalPathReturnsGroupWithAdditionalPath() {
		given(this.delegate.get("liveness")).willReturn(this.group);
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, true);
		HealthEndpointGroup liveness = availabilityProbes.get("liveness");
		assertThat(liveness).isNotNull();
		AdditionalHealthEndpointPath additionalPath = liveness.getAdditionalPath();
		assertThat(additionalPath).isNotNull();
		assertThat(additionalPath.getValue()).isEqualTo("/livez");
	}

	@Test
	void getWhenProbeNotInDelegateReturnsProbeGroup() {
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		assertThat(availabilityProbes.get("liveness")).isInstanceOf(AvailabilityProbesHealthEndpointGroup.class);
	}

	@Test
	void getWhenNotProbeAndNotInDelegateReturnsNull() {
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		assertThat(availabilityProbes.get("mygroup")).isNull();
	}

	@Test
	void getLivenessProbeHasOnlyLivenessStateAsMember() {
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		HealthEndpointGroup probeGroup = availabilityProbes.get("liveness");
		assertThat(probeGroup).isNotNull();
		assertThat(probeGroup.isMember("livenessState")).isTrue();
		assertThat(probeGroup.isMember("readinessState")).isFalse();
	}

	@Test
	void getReadinessProbeHasOnlyReadinessStateAsMember() {
		HealthEndpointGroups availabilityProbes = new AvailabilityProbesHealthEndpointGroups(this.delegate, false);
		HealthEndpointGroup probeGroup = availabilityProbes.get("readiness");
		assertThat(probeGroup).isNotNull();
		assertThat(probeGroup.isMember("livenessState")).isFalse();
		assertThat(probeGroup.isMember("readinessState")).isTrue();
	}

}
