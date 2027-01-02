/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.error;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import org.springframework.boot.web.error.ErrorAttributeOptions.Include;
import org.springframework.boot.web.error.ErrorAttributeOptions.KeyFormat;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ErrorAttributeOptions}.
 *
 * @author Wanderlei Souza
 * @author Stephane Nicoll
 * @author Jashanpreet Singh
 */
class ErrorAttributesOptionsTests {

	@Test
	void includingFromEmptyAttributesReturnAddedEntry() {
		ErrorAttributeOptions options = ErrorAttributeOptions.of(EnumSet.noneOf(Include.class));
		assertThat(options.including(Include.EXCEPTION).getIncludes()).containsOnly(Include.EXCEPTION);
	}

	@Test
	void includingFromMatchingAttributesDoesNotModifyOptions() {
		ErrorAttributeOptions options = ErrorAttributeOptions.of(EnumSet.of(Include.EXCEPTION, Include.STACK_TRACE));
		assertThat(options.including(Include.EXCEPTION).getIncludes()).containsOnly(Include.EXCEPTION,
				Include.STACK_TRACE);
	}

	@Test
	void excludingFromEmptyAttributesReturnEmptyList() {
		ErrorAttributeOptions options = ErrorAttributeOptions.of(EnumSet.noneOf(Include.class));
		assertThat(options.excluding(Include.EXCEPTION).getIncludes()).isEmpty();
	}

	@Test
	void excludingFromMatchingAttributesRemoveMatch() {
		ErrorAttributeOptions options = ErrorAttributeOptions.of(EnumSet.of(Include.EXCEPTION, Include.STACK_TRACE));
		assertThat(options.excluding(Include.EXCEPTION).getIncludes()).containsOnly(Include.STACK_TRACE);
	}

	@Test
	void defaultsUseCamelCaseKeyFormat() {
		assertThat(ErrorAttributeOptions.defaults().getKeyFormat()).isEqualTo(KeyFormat.CAMEL_CASE);
	}

	@Test
	void withKeyFormatUpdatesKeyFormat() {
		ErrorAttributeOptions options = ErrorAttributeOptions.defaults().withKeyFormat(KeyFormat.SNAKE_CASE);
		assertThat(options.getKeyFormat()).isEqualTo(KeyFormat.SNAKE_CASE);
		assertThat(options.getIncludes()).containsExactlyInAnyOrder(Include.PATH, Include.STATUS, Include.ERROR);
	}

	@Test
	void includingPreservesKeyFormat() {
		ErrorAttributeOptions options = ErrorAttributeOptions.defaults()
			.withKeyFormat(KeyFormat.KEBAB_CASE)
			.including(Include.MESSAGE);
		assertThat(options.getKeyFormat()).isEqualTo(KeyFormat.KEBAB_CASE);
		assertThat(options.getIncludes()).contains(Include.MESSAGE);
	}

	@Test
	void excludingPreservesKeyFormat() {
		ErrorAttributeOptions options = ErrorAttributeOptions.defaults()
			.withKeyFormat(KeyFormat.SNAKE_CASE)
			.excluding(Include.PATH);
		assertThat(options.getKeyFormat()).isEqualTo(KeyFormat.SNAKE_CASE);
		assertThat(options.getIncludes()).doesNotContain(Include.PATH);
	}

	@Test
	void formatKeysLeavesCamelCaseUnchanged() {
		Map<String, @Nullable Object> errorAttributes = new LinkedHashMap<>();
		errorAttributes.put("requestId", "123");
		errorAttributes.put("status", 404);
		assertThat(ErrorAttributeOptions.defaults().formatKeys(errorAttributes)).isSameAs(errorAttributes);
	}

	@Test
	void formatKeysConvertsToSnakeCase() {
		Map<String, @Nullable Object> errorAttributes = new LinkedHashMap<>();
		errorAttributes.put("requestId", "123");
		errorAttributes.put("status", 404);
		Map<String, @Nullable Object> formatted = ErrorAttributeOptions.defaults()
			.withKeyFormat(KeyFormat.SNAKE_CASE)
			.formatKeys(errorAttributes);
		assertThat(formatted).containsExactly(Map.entry("request_id", "123"), Map.entry("status", 404));
	}

	@Test
	void formatKeysConvertsToKebabCase() {
		Map<String, @Nullable Object> errorAttributes = new LinkedHashMap<>();
		errorAttributes.put("requestId", "123");
		errorAttributes.put("status", 404);
		Map<String, @Nullable Object> formatted = ErrorAttributeOptions.defaults()
			.withKeyFormat(KeyFormat.KEBAB_CASE)
			.formatKeys(errorAttributes);
		assertThat(formatted).containsExactly(Map.entry("request-id", "123"), Map.entry("status", 404));
	}

	@Test
	void keyFormatConvertsCamelCaseKeys() {
		assertThat(KeyFormat.CAMEL_CASE.format("requestId")).isEqualTo("requestId");
		assertThat(KeyFormat.SNAKE_CASE.format("requestId")).isEqualTo("request_id");
		assertThat(KeyFormat.KEBAB_CASE.format("requestId")).isEqualTo("request-id");
		assertThat(KeyFormat.SNAKE_CASE.format("status")).isEqualTo("status");
	}

}
