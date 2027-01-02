/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.error;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * Options controlling the contents of {@code ErrorAttributes}.
 *
 * @author Scott Frederick
 * @author Phillip Webb
 * @author Jashanpreet Singh
 * @since 2.3.0
 */
public final class ErrorAttributeOptions {

	private final Set<Include> includes;

	private final KeyFormat keyFormat;

	private ErrorAttributeOptions(Set<Include> includes) {
		this(includes, KeyFormat.CAMEL_CASE);
	}

	private ErrorAttributeOptions(Set<Include> includes, KeyFormat keyFormat) {
		this.includes = includes;
		this.keyFormat = keyFormat;
	}

	/**
	 * Get the option for including the specified attribute in the error response.
	 * @param include error attribute to get
	 * @return {@code true} if the {@code Include} attribute is included in the error
	 * response, {@code false} otherwise
	 */
	public boolean isIncluded(Include include) {
		return this.includes.contains(include);
	}

	/**
	 * Get all options for including attributes in the error response.
	 * @return the options
	 */
	public Set<Include> getIncludes() {
		return this.includes;
	}

	/**
	 * Get the format used for error attribute keys.
	 * @return the key format
	 * @since 4.3.0
	 */
	public KeyFormat getKeyFormat() {
		return this.keyFormat;
	}

	/**
	 * Return an {@code ErrorAttributeOptions} that includes the specified attribute
	 * {@link Include} options.
	 * @param includes error attributes to include
	 * @return an {@code ErrorAttributeOptions}
	 */
	public ErrorAttributeOptions including(Include... includes) {
		EnumSet<Include> updated = copyIncludes();
		updated.addAll(Arrays.asList(includes));
		return new ErrorAttributeOptions(Collections.unmodifiableSet(updated), this.keyFormat);
	}

	/**
	 * Return an {@code ErrorAttributeOptions} that excludes the specified attribute
	 * {@link Include} options.
	 * @param excludes error attributes to exclude
	 * @return an {@code ErrorAttributeOptions}
	 */
	public ErrorAttributeOptions excluding(Include... excludes) {
		EnumSet<Include> updated = copyIncludes();
		Arrays.stream(excludes).forEach(updated::remove);
		return new ErrorAttributeOptions(Collections.unmodifiableSet(updated), this.keyFormat);
	}

	/**
	 * Return an {@code ErrorAttributeOptions} that uses the given key format.
	 * @param keyFormat the key format
	 * @return an {@code ErrorAttributeOptions}
	 * @since 4.3.0
	 */
	public ErrorAttributeOptions withKeyFormat(KeyFormat keyFormat) {
		return new ErrorAttributeOptions(this.includes, keyFormat);
	}

	/**
	 * Remove elements from the given map if they are not included in this set of options.
	 * @param map the map to update
	 * @since 3.2.7
	 */
	public void retainIncluded(Map<String, @Nullable Object> map) {
		for (Include candidate : Include.values()) {
			if (!this.includes.contains(candidate)) {
				map.remove(candidate.key);
			}
		}
	}

	/**
	 * Format the top-level keys of the given map according to {@link #getKeyFormat()}.
	 * Nested maps and collections are left unchanged. When the key format is
	 * {@link KeyFormat#CAMEL_CASE}, the given map is returned as-is.
	 * @param errorAttributes the error attributes
	 * @return a map with formatted keys
	 * @since 4.3.0
	 */
	public Map<String, @Nullable Object> formatKeys(Map<String, @Nullable Object> errorAttributes) {
		if (this.keyFormat == KeyFormat.CAMEL_CASE) {
			return errorAttributes;
		}
		Map<String, @Nullable Object> formattedErrorAttributes = new LinkedHashMap<>();
		errorAttributes.forEach((key, value) -> formattedErrorAttributes.put(this.keyFormat.format(key), value));
		return formattedErrorAttributes;
	}

	private EnumSet<Include> copyIncludes() {
		return (this.includes.isEmpty()) ? EnumSet.noneOf(Include.class) : EnumSet.copyOf(this.includes);
	}

	/**
	 * Create an {@code ErrorAttributeOptions} with defaults.
	 * @return an {@code ErrorAttributeOptions}
	 */
	public static ErrorAttributeOptions defaults() {
		return of(Include.PATH, Include.STATUS, Include.ERROR);
	}

	/**
	 * Create an {@code ErrorAttributeOptions} that includes the specified attribute
	 * {@link Include} options.
	 * @param includes error attributes to include
	 * @return an {@code ErrorAttributeOptions}
	 */
	public static ErrorAttributeOptions of(Include... includes) {
		return of(Arrays.asList(includes));
	}

	/**
	 * Create an {@code ErrorAttributeOptions} that includes the specified attribute
	 * {@link Include} options.
	 * @param includes error attributes to include
	 * @return an {@code ErrorAttributeOptions}
	 */
	public static ErrorAttributeOptions of(Collection<Include> includes) {
		return new ErrorAttributeOptions(
				(includes.isEmpty()) ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(includes)));
	}

	/**
	 * Error attributes that can be included in an error response.
	 */
	public enum Include {

		/**
		 * Include the exception class name attribute.
		 */
		EXCEPTION("exception"),

		/**
		 * Include the stack trace attribute.
		 */
		STACK_TRACE("trace"),

		/**
		 * Include the message attribute.
		 */
		MESSAGE("message"),

		/**
		 * Include the binding errors attribute.
		 */
		BINDING_ERRORS("errors"),

		/**
		 * Include the HTTP status code.
		 * @since 3.2.7
		 */
		STATUS("status"),

		/**
		 * Include the HTTP status code.
		 * @since 3.2.7
		 */
		ERROR("error"),

		/**
		 * Include the request path.
		 * @since 3.3.0
		 */
		PATH("path");

		private final String key;

		Include(String key) {
			this.key = key;
		}

	}

	/**
	 * Format used for error attribute keys.
	 *
	 * @since 4.3.0
	 */
	public enum KeyFormat {

		/**
		 * Camel case keys, for example {@code requestId}.
		 */
		CAMEL_CASE,

		/**
		 * Snake case keys, for example {@code request_id}.
		 */
		SNAKE_CASE,

		/**
		 * Kebab case keys, for example {@code request-id}.
		 */
		KEBAB_CASE;

		/**
		 * Format the given key.
		 * @param key the key to format
		 * @return the formatted key
		 */
		public String format(String key) {
			return switch (this) {
				case CAMEL_CASE -> key;
				case SNAKE_CASE -> separateCamelCase(key, '_');
				case KEBAB_CASE -> separateCamelCase(key, '-');
			};
		}

		private static String separateCamelCase(String key, char separator) {
			StringBuilder formatted = new StringBuilder(key.length() + 4);
			for (int i = 0; i < key.length(); i++) {
				char character = key.charAt(i);
				if (Character.isUpperCase(character)) {
					if (i > 0) {
						formatted.append(separator);
					}
					formatted.append(Character.toLowerCase(character));
				}
				else {
					formatted.append(character);
				}
			}
			return formatted.toString();
		}

	}

}
