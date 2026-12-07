/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.logging.log4j2;

import java.util.Properties;

import org.apache.logging.log4j.util.PropertiesPropertySource;
import org.apache.logging.log4j.util.SystemPropertiesPropertySource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link SpringEnvironmentPropertySource}.
 *
 * @author Phillip Webb
 */
class SpringEnvironmentPropertySourceTests {

	private MockEnvironment environment;

	private SpringEnvironmentPropertySource propertySource;

	@BeforeEach
	void setup() {
		this.environment = new MockEnvironment();
		this.environment.setProperty("spring", "boot");
		this.propertySource = new SpringEnvironmentPropertySource();
		this.propertySource.setEnvironment(this.environment);
	}

	@Test
	void getPriorityIsOrderedCorrectly() {
		int priority = this.propertySource.getPriority();
		assertThat(priority).isEqualTo(-100);
		assertThat(priority).isLessThan(new SystemPropertiesPropertySource().getPriority());
		assertThat(priority).isLessThan(new PropertiesPropertySource(new Properties()).getPriority());
	}

	@Test
	void getPropertyWhenInEnvironmentReturnsValue() {
		assertThat(this.propertySource.getProperty("spring")).isEqualTo("boot");
	}

	@Test
	void getPropertyWhenEnvironmentIsNullReturnsNull() {
		this.propertySource.setEnvironment(null);
		assertThat(this.propertySource.getProperty("spring")).isNull();
	}

	@Test
	void getPropertyWhenNotInEnvironmentReturnsNull() {
		assertThat(this.propertySource.getProperty("nope")).isNull();
	}

	@Test
	void containsPropertyWhenInEnvironmentReturnsTrue() {
		assertThat(this.propertySource.containsProperty("spring")).isTrue();
	}

	@Test
	void containsPropertyWhenEnvironmentIsNullReturnsFalse() {
		this.propertySource.setEnvironment(null);
		assertThat(this.propertySource.containsProperty("spring")).isFalse();
	}

	@Test
	void containsPropertyWhenNotInEnvironmentReturnsFalse() {
		assertThat(this.propertySource.containsProperty("nope")).isFalse();
	}

}
