/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.hazelcast.health;

import com.hazelcast.core.HazelcastException;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.LifecycleService;
import org.junit.jupiter.api.Test;

import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.hazelcast.autoconfigure.HazelcastAutoConfiguration;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.testsupport.classpath.resources.WithResource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link HazelcastHealthIndicator}.
 *
 * @author Dmytro Nosan
 * @author Stephane Nicoll
 * @author Tommy Karlsson
 */
@WithResource(name = "hazelcast.xml", content = """
		<hazelcast xmlns="http://www.hazelcast.com/schema/config"
				   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
				   xsi:schemaLocation="http://www.hazelcast.com/schema/config
		           http://www.hazelcast.com/schema/config/hazelcast-config-5.0.xsd">
			<instance-name>actuator-hazelcast</instance-name>
			<map name="defaultCache" />
			<network>
				<join>
					<auto-detection enabled="false"/>
					<multicast enabled="false"/>
				</join>
			</network>
		</hazelcast>
		""")
class HazelcastHealthIndicatorTests {

	@Test
	void hazelcastUp() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(HazelcastAutoConfiguration.class))
			.withPropertyValues("spring.hazelcast.config=hazelcast.xml")
			.run((context) -> {
				HazelcastInstance hazelcast = context.getBean(HazelcastInstance.class);
				Health health = new HazelcastHealthIndicator(hazelcast).health();
				assertThat(health.getStatus()).isEqualTo(Status.UP);
				assertThat(health.getDetails()).containsOnlyKeys("name", "uuid")
					.containsEntry("name", "actuator-hazelcast");
				assertThat(health.getDetails().get("uuid")).asString().isNotEmpty();
			});
	}

	@Test
	void hazelcastShutdown() {
		new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(HazelcastAutoConfiguration.class))
			.withPropertyValues("spring.hazelcast.config=hazelcast.xml")
			.run((context) -> {
				HazelcastInstance hazelcast = context.getBean(HazelcastInstance.class);
				hazelcast.shutdown();
				Health health = new HazelcastHealthIndicator(hazelcast).health();
				assertThat(health.getStatus()).isEqualTo(Status.DOWN);
			});
	}

	@Test
	void hazelcastLifecycleNotRunning() {
		HazelcastInstance hazelcast = mockHazelcastInstance(false);
		Health health = new HazelcastHealthIndicator(hazelcast).health();
		assertThat(health.getStatus()).isEqualTo(Status.DOWN);
		then(hazelcast).should().getLifecycleService();
		then(hazelcast).shouldHaveNoMoreInteractions();
	}

	@Test
	void hazelcastDown() {
		HazelcastInstance hazelcast = mockHazelcastInstance(true);
		given(hazelcast.executeTransaction(any())).willThrow(new HazelcastException());
		Health health = new HazelcastHealthIndicator(hazelcast).health();
		assertThat(health.getStatus()).isEqualTo(Status.DOWN);
		then(hazelcast).should().getLifecycleService();
		then(hazelcast).should().executeTransaction(any());
		then(hazelcast).shouldHaveNoMoreInteractions();
	}

	private static HazelcastInstance mockHazelcastInstance(boolean isRunning) {
		LifecycleService lifecycleService = mock(LifecycleService.class);
		given(lifecycleService.isRunning()).willReturn(isRunning);
		HazelcastInstance hazelcastInstance = mock(HazelcastInstance.class);
		given(hazelcastInstance.getLifecycleService()).willReturn(lifecycleService);
		return hazelcastInstance;
	}

}
