/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.logging.structured;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.boot.json.JsonWriter;
import org.springframework.boot.json.JsonWriter.MemberPath;
import org.springframework.boot.json.JsonWriter.Members;
import org.springframework.boot.json.JsonWriter.NameProcessor;
import org.springframework.boot.util.Instantiator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

/**
 * Tests for {@link StructuredLoggingJsonPropertiesJsonMembersCustomizer}.
 *
 * @author Phillip Webb
 * @author Yanming Zhou
 */
@ExtendWith(MockitoExtension.class)
class StructuredLoggingJsonPropertiesJsonMembersCustomizerTests {

	@Mock
	@SuppressWarnings("rawtypes")
	private Instantiator instantiator;

	@Test
	void customizeWhenHasExcludeFiltersMember() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Collections.emptySet(),
				Set.of("a"), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).doesNotContain("a").contains("b");
	}

	@Test
	void customizeWhenHasIncludeFiltersOtherMembers() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("a"),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).contains("a")
			.doesNotContain("b")
			.doesNotContain("c")
			.doesNotContain("d");
	}

	@Test
	void customizeWhenHasIncludeAndExcludeFiltersMembers() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("a", "b"), Set.of("b"),
				Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).contains("a")
			.doesNotContain("b")
			.doesNotContain("c")
			.doesNotContain("d");
	}

	@Test
	void customizeWhenHasNestedIncludeIncludesOnlyTheNestedMember() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("x.y"),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeNestedSampleJson(customizer)).isEqualTo("{\"x\":{\"y\":\"y\"}}");
	}

	@Test
	void customizeWhenHasNestedIncludeIncludesAncestorsAndDescendants() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("x"),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeNestedSampleJson(customizer)).isEqualTo("{\"x\":{\"y\":\"y\",\"z\":\"z\"}}");
	}

	@Test
	void customizeWhenHasNestedIncludeAndExcludeExcludesMember() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("x"), Set.of("x.z"),
				Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeNestedSampleJson(customizer)).isEqualTo("{\"x\":{\"y\":\"y\"}}");
	}

	@Test
	void customizeWhenHasNestedIncludeDoesNotIncludePathsWithTheSamePrefix() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("x.y"),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(customizer.filterPath(MemberPath.of("x.y"))).isFalse();
		assertThat(customizer.filterPath(MemberPath.of("x.yy"))).isTrue();
		assertThat(customizer.filterPath(MemberPath.of("x.yy.z"))).isTrue();
	}

	@Test
	void customizeWhenHasNestedIncludeIncludesIndexedDescendants() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("x"),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(customizer.filterPath(MemberPath.of("x[0].y"))).isFalse();
		assertThat(customizer.filterPath(MemberPath.of("xy"))).isTrue();
	}

	@Test
	void customizeWhenHasIndexedNestedIncludeIncludesAncestors() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Set.of("x[0].y"),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(customizer.filterPath(MemberPath.of("x"))).isFalse();
		assertThat(customizer.filterPath(MemberPath.of("x[0]"))).isFalse();
		assertThat(customizer.filterPath(MemberPath.of("x[0].y"))).isFalse();
		assertThat(customizer.filterPath(MemberPath.of("x[0].z"))).isTrue();
		assertThat(customizer.filterPath(MemberPath.of("x[1].y"))).isTrue();
	}

	@Test
	void customizeWhenHasRenameRenamesMember() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Collections.emptySet(),
				Collections.emptySet(), Map.of("a", "z"), Collections.emptyMap(), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).contains("\"z\":\"a\"");
	}

	@Test
	void customizeWhenHasAddAddsMember() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Collections.emptySet(),
				Collections.emptySet(), Collections.emptyMap(), Map.of("z", "z"), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).contains("\"z\":\"z\"");
	}

	@Test
	void customizeWhenHasNestedAddAddsMember() {
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Collections.emptySet(),
				Collections.emptySet(), Collections.emptyMap(), Map.of("y.z", "yz"), null, null, null);
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, true);
		assertThat(writeSampleJson(customizer)).contains("\"y\":{\"z\":\"yz\"}");
	}

	@Test
	@SuppressWarnings("unchecked")
	void customizeWhenHasCustomizerCustomizesMember() {
		StructuredLoggingJsonMembersCustomizer<?> uppercaseCustomizer = (members) -> members
			.applyingNameProcessor(NameProcessor.of(String::toUpperCase));
		given(this.instantiator.instantiateType(TestCustomizer.class)).willReturn(uppercaseCustomizer);
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Collections.emptySet(),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null,
				Set.of(TestCustomizer.class));
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).contains("\"A\":\"a\"");
	}

	@Test
	@SuppressWarnings("unchecked")
	void customizeWhenHasCustomizersCustomizesMember() {
		given(this.instantiator.instantiateType(FooCustomizer.class)).willReturn(new FooCustomizer());
		given(this.instantiator.instantiateType(BarCustomizer.class)).willReturn(new BarCustomizer());
		StructuredLoggingJsonProperties properties = new StructuredLoggingJsonProperties(Collections.emptySet(),
				Collections.emptySet(), Collections.emptyMap(), Collections.emptyMap(), null, null,
				Set.of(FooCustomizer.class, BarCustomizer.class));
		StructuredLoggingJsonPropertiesJsonMembersCustomizer customizer = new StructuredLoggingJsonPropertiesJsonMembersCustomizer(
				this.instantiator, properties, false);
		assertThat(writeSampleJson(customizer)).contains("\"foo\":\"foo\"").contains("\"bar\":\"bar\"");
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private String writeSampleJson(StructuredLoggingJsonMembersCustomizer customizer) {
		return JsonWriter.of((members) -> {
			members.add("a", "a");
			members.add("b", "b");
			members.add("c", "c");
			customizer.customize(members);
		}).writeToString(new Object());
	}

	private String writeNestedSampleJson(StructuredLoggingJsonMembersCustomizer<Object> customizer) {
		return JsonWriter.of((members) -> {
			members.add("x").usingMembers((x) -> {
				x.add("y", "y");
				x.add("z", "z");
			});
			members.add("w", "w");
			customizer.customize(members);
		}).writeToString(new Object());
	}

	static class TestCustomizer implements StructuredLoggingJsonMembersCustomizer<String> {

		@Override
		public void customize(Members<String> members) {
		}

	}

	static class FooCustomizer implements StructuredLoggingJsonMembersCustomizer<String> {

		@Override
		public void customize(Members<String> members) {
			members.add("foo", "foo");
		}

	}

	static class BarCustomizer implements StructuredLoggingJsonMembersCustomizer<String> {

		@Override
		public void customize(Members<String> members) {
			members.add("bar", "bar");
		}

	}

}
