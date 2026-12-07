/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.context.config;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * User-provided hint for file attributes, like extension or encoding.
 *
 * @author Phillip Webb
 * @author Moritz Halbritter
 */
final class FileHint {

	private static final FileHint NONE = new FileHint(Collections.emptyMap());

	private final Map<String, String> attributes;

	private FileHint(Map<String, String> attributes) {
		this.attributes = attributes;
	}

	/**
	 * Return {@code true} if the hint is present.
	 * @return if the hint is present
	 */
	boolean isPresent() {
		return getExtension() != null || getEncoding() != null;
	}

	/**
	 * Returns the extension.
	 * @return the extension
	 */
	@Nullable String getExtension() {
		String extension = this.attributes.get("extension");
		if (extension == null) {
			return null;
		}
		if (!extension.startsWith(".")) {
			return null;
		}
		return extension;
	}

	/**
	 * Return the extension from the hint or return the {@code fallback} if the extension
	 * is not present.
	 * @param fallback the fallback extension
	 * @return the extension either from the hint or fallback
	 */
	String getExtensionOrElse(String fallback) {
		String extension = getExtension();
		return (extension != null) ? extension : fallback;
	}

	/**
	 * Returns the encoding.
	 * @return the encoding
	 */
	@Nullable String getEncoding() {
		return this.attributes.get("encoding");
	}

	/**
	 * Returns the encoding as a {@link Charset}.
	 * @return the encoding as a {@link Charset}
	 */
	@Nullable Charset getEncodingAsCharset() {
		String encoding = getEncoding();
		return (encoding != null) ? Charset.forName(encoding) : null;
	}

	@Override
	public String toString() {
		return "FileHint{attributes=" + this.attributes + '}';
	}

	/**
	 * Return the {@link FileHint} from the given value. Only the bracketed groups at the
	 * end of the value are considered, any other bracket is part of the value.
	 * @param value the source value
	 * @return the {@link FileHint}
	 */
	static FileHint from(String value) {
		int start = findHintStart(value);
		if (start == -1) {
			return NONE;
		}
		List<String> betweenBrackets = findBetweenBrackets(value.substring(start));
		Map<String, String> attributes = new HashMap<>();
		for (String entry : betweenBrackets) {
			String cleaned = entry.trim();
			if (cleaned.isEmpty()) {
				continue;
			}
			int equals = cleaned.indexOf('=');
			if (equals == -1) {
				attributes.put("extension", cleaned);
			}
			else {
				attributes.put(cleaned.substring(0, equals).trim(), cleaned.substring(equals + 1).trim());
			}
		}
		return new FileHint(Collections.unmodifiableMap(attributes));
	}

	private static List<String> findBetweenBrackets(String value) {
		List<String> collected = new ArrayList<>();
		StringBuilder buffer = new StringBuilder();
		int brackets = 0;
		for (int i = 0; i < value.length(); i++) {
			char c = value.charAt(i);
			if (c == '[') {
				if (brackets > 0) {
					buffer.append(c);
				}
				brackets++;
			}
			else if (c == ']') {
				brackets--;
				if (brackets > 0) {
					buffer.append(c);
				}
				else if (brackets == 0 && !buffer.isEmpty()) {
					collected.add(buffer.toString());
					buffer.setLength(0);
				}
			}
			else if (brackets > 0) {
				buffer.append(c);
			}
		}
		return collected;
	}

	/**
	 * Remove the hint at the end of the given value, if any. Brackets that are not part
	 * of the trailing bracketed groups are kept.
	 * @param value the source value
	 * @return the value without any hint
	 */
	static String removeFrom(String value) {
		int start = findHintStart(value);
		return (start != -1) ? value.substring(0, start) : value;
	}

	/**
	 * Return the index of the first bracket of the hint at the end of the given value.
	 * Brackets that are not part of the trailing bracketed groups are ignored.
	 * @param value the source value
	 * @return the index of the start of the hint or {@code -1} if there is no hint
	 */
	private static int findHintStart(String value) {
		int start = -1;
		int depth = 0;
		for (int i = value.length() - 1; i >= 0; i--) {
			char c = value.charAt(i);
			if (c == ']') {
				depth++;
			}
			else if (c == '[' && depth > 0) {
				if (--depth == 0) {
					start = i;
				}
			}
			else if (depth == 0) {
				break;
			}
		}
		return start;
	}

}
