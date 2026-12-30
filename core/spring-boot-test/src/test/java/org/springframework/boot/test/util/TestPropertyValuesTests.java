/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.test.util;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.util.TestPropertyValues.Pair;
import org.springframework.boot.test.util.TestPropertyValues.Type;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * Tests for {@link TestPropertyValues}.
 *
 * @author Madhura Bhave
 * @author Phillip Webb
 */
class TestPropertyValuesTests {

	private final ConfigurableEnvironment environment = new StandardEnvironment();

	@Test
	void ofStringArrayCreatesValues() {
		TestPropertyValues.of("spring:boot", "version:latest").applyTo(this.environment);
		assertThat(this.environment.getProperty("spring")).isEqualTo("boot");
		assertThat(this.environment.getProperty("version")).isEqualTo("latest");
	}

	@Test
	void ofIterableCreatesValues() {
		TestPropertyValues.of(Arrays.asList("spring:boot", "version:latest")).applyTo(this.environment);
		assertThat(this.environment.getProperty("spring")).isEqualTo("boot");
		assertThat(this.environment.getProperty("version")).isEqualTo("latest");
	}

	@Test
	void ofStreamCreatesValues() {
		TestPropertyValues.of(Stream.of("spring:boot", "version:latest")).applyTo(this.environment);
		assertThat(this.environment.getProperty("spring")).isEqualTo("boot");
		assertThat(this.environment.getProperty("version")).isEqualTo("latest");
	}

	@Test
	void ofParallelStreamCreatesValuesInEncounterOrder() {
		Stream<String> values = IntStream.range(0, 100)
			.boxed()
			.flatMap((index) -> Stream.of("example.key" + index + "=" + index, "example.last=" + index))
			.parallel();
		TestPropertyValues.of(values).applyTo(this.environment);
		assertThat(this.environment.getProperty("example.last")).isEqualTo("99");
		for (int i = 0; i < 100; i++) {
			assertThat(this.environment.getProperty("example.key" + i)).isEqualTo(Integer.toString(i));
		}
	}

	@Test
	void ofMapCreatesValues() {
		Map<String, String> map = new LinkedHashMap<>();
		map.put("spring", "boot");
		map.put("version", "latest");
		TestPropertyValues.of(map).applyTo(this.environment);
		assertThat(this.environment.getProperty("spring")).isEqualTo("boot");
		assertThat(this.environment.getProperty("version")).isEqualTo("latest");
	}

	@Test
	void ofMappedStreamCreatesValues() {
		TestPropertyValues.of(Stream.of("spring|boot", "version|latest"), (string) -> {
			String[] split = string.split("\\|");
			return Pair.of(split[0], split[1]);
		}).applyTo(this.environment);
		assertThat(this.environment.getProperty("spring")).isEqualTo("boot");
		assertThat(this.environment.getProperty("version")).isEqualTo("latest");
	}

	@Test
	void applyToEnvironmentShouldAttachConfigurationPropertySource() {
		TestPropertyValues.of("foo.bar=baz").applyTo(this.environment);
		PropertySource<?> source = this.environment.getPropertySources().get("configurationProperties");
		assertThat(source).isNotNull();
	}

	@Test
	void applyToDefaultPropertySource() {
		TestPropertyValues.of("foo.bar=baz", "hello.world=hi").applyTo(this.environment);
		assertThat(this.environment.getProperty("foo.bar")).isEqualTo("baz");
		assertThat(this.environment.getProperty("hello.world")).isEqualTo("hi");
	}

	@Test
	void applyToSystemPropertySource() {
		TestPropertyValues.of("FOO_BAR=BAZ").applyTo(this.environment, Type.SYSTEM_ENVIRONMENT);
		assertThat(this.environment.getProperty("foo.bar")).isEqualTo("BAZ");
		assertThat(this.environment.getPropertySources()
			.contains("test-" + StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME)).isTrue();
	}

	@Test
	void applyToWithSpecificName() {
		TestPropertyValues.of("foo.bar=baz").applyTo(this.environment, Type.MAP, "other");
		assertThat(this.environment.getPropertySources().get("other")).isNotNull();
		assertThat(this.environment.getProperty("foo.bar")).isEqualTo("baz");
	}

	@Test
	void applyToExistingNameAndDifferentTypeShouldOverrideExistingOne() {
		TestPropertyValues.of("foo.bar=baz", "hello.world=hi").applyTo(this.environment, Type.MAP, "other");
		TestPropertyValues.of("FOO_BAR=BAZ").applyTo(this.environment, Type.SYSTEM_ENVIRONMENT, "other");
		assertThat(this.environment.getPropertySources().get("other"))
			.isInstanceOf(SystemEnvironmentPropertySource.class);
		assertThat(this.environment.getProperty("foo.bar")).isEqualTo("BAZ");
		assertThat(this.environment.getProperty("hello.world")).isNull();
	}

	@Test
	void applyToExistingNameAndSameTypeShouldMerge() {
		TestPropertyValues.of("foo.bar=baz", "hello.world=hi").applyTo(this.environment, Type.MAP);
		TestPropertyValues.of("foo.bar=new").applyTo(this.environment, Type.MAP);
		assertThat(this.environment.getProperty("foo.bar")).isEqualTo("new");
		assertThat(this.environment.getProperty("hello.world")).isEqualTo("hi");
	}

	@Test
	void andShouldChainAndAddSingleKeyValue() {
		TestPropertyValues.of("foo.bar=baz")
			.and("hello.world=hi")
			.and("bling.blah=bing")
			.applyTo(this.environment, Type.MAP);
		assertThat(this.environment.getProperty("foo.bar")).isEqualTo("baz");
		assertThat(this.environment.getProperty("hello.world")).isEqualTo("hi");
		assertThat(this.environment.getProperty("bling.blah")).isEqualTo("bing");
	}

	@Test
	void applyToSystemPropertiesWithCallableShouldSetSystemProperties() {
		TestPropertyValues.of("foo=bar").applyToSystemProperties(() -> {
			assertThat(System.getProperty("foo")).isEqualTo("bar");
			return null;
		});
	}

	@Test
	void applyToSystemPropertiesWithRunnableShouldSetSystemProperties() {
		TestPropertyValues.of("foo=bar")
			.applyToSystemProperties(() -> assertThat(System.getProperty("foo")).isEqualTo("bar"));
	}

	@Test
	void applyToSystemPropertiesShouldRestoreSystemProperties() {
		System.setProperty("foo", "bar1");
		System.clearProperty("baz");
		try {
			TestPropertyValues.of("foo=bar2", "baz=bing").applyToSystemProperties(() -> {
				assertThat(System.getProperty("foo")).isEqualTo("bar2");
				assertThat(System.getProperty("baz")).isEqualTo("bing");
				return null;
			});
			assertThat(System.getProperty("foo")).isEqualTo("bar1");
			assertThat(System.getProperties()).doesNotContainKey("baz");
		}
		finally {
			System.clearProperty("foo");
		}
	}

	@Test
	void applyToSystemPropertiesShouldRestoreEmptySystemProperty() {
		System.setProperty("foo", "");
		try {
			TestPropertyValues.of("foo=bar").applyToSystemProperties(() -> {
				assertThat(System.getProperty("foo")).isEqualTo("bar");
				return null;
			});
			assertThat(System.getProperty("foo")).isEmpty();
		}
		finally {
			System.clearProperty("foo");
		}
	}

	@Test
	void applyToSystemPropertiesWhenValueIsNullShouldRemoveProperty() {
		System.setProperty("foo", "bar1");
		try {
			TestPropertyValues.of("foo").applyToSystemProperties(() -> {
				assertThat(System.getProperties()).doesNotContainKey("foo");
				return null;
			});
			assertThat(System.getProperty("foo")).isEqualTo("bar1");
		}
		finally {
			System.clearProperty("foo");
		}
	}

	@Test
	void pairOfCreatesPair() {
		Map<String, @Nullable Object> map = new LinkedHashMap<>();
		Pair pair = Pair.of("spring", "boot");
		assertThat(pair).isNotNull();
		pair.addTo(map);
		assertThat(map).containsOnly(entry("spring", "boot"));
	}

	@Test
	void pairOfWhenNameAndValueAreEmptyReturnsPair() {
		assertThat(Pair.of("", "")).isNotNull();
	}

	@Test
	void pairFromMapEntryCreatesPair() {
		Map<String, @Nullable Object> map = new LinkedHashMap<>();
		Pair pair = Pair.fromMapEntry(entry("spring", "boot"));
		assertThat(pair).isNotNull();
		pair.addTo(map);
		assertThat(map).containsOnly(entry("spring", "boot"));
	}

	@Test
	void pairFromMapEntryWithEmptyKeyCreatesPair() {
		Map<String, @Nullable Object> map = new LinkedHashMap<>();
		Pair pair = Pair.fromMapEntry(entry("", "empty-key"));
		assertThat(pair).isNotNull();
		pair.addTo(map);
		assertThat(map).containsOnly(entry("", "empty-key"));
	}

}
