/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.util.StringUtils;

/**
 * Parser for the W3C Baggage HTTP header as defined in the
 * <a href="https://www.w3.org/TR/baggage/#header-content">W3C Baggage specification</a>.
 *
 * @author Moritz Halbritter
 */
final class W3CHeaderParser {

	private W3CHeaderParser() {
	}

	/**
	 * Parses a W3C Baggage header value into a map of key-value pairs. Properties
	 * attached to list members are ignored. Values are percent-decoded.
	 * @param header the baggage header string to parse
	 * @return the baggage entries
	 */
	static Map<String, String> parse(String header) {
		if (!StringUtils.hasLength(header)) {
			return Collections.emptyMap();
		}
		Map<String, String> result = new LinkedHashMap<>();
		for (String part : header.split(",", -1)) {
			part = part.strip();
			if (part.isEmpty()) {
				continue;
			}
			int semicolon = part.indexOf(';');
			String keyValue = (semicolon != -1) ? part.substring(0, semicolon) : part;
			int equals = keyValue.indexOf('=');
			if (equals == -1) {
				continue;
			}
			String key = keyValue.substring(0, equals).strip();
			String value = keyValue.substring(equals + 1).strip();
			if (key.isEmpty()) {
				continue;
			}
			result.put(key, percentDecode(value));
		}
		return result;
	}

	private static String percentDecode(String value) {
		if (value.indexOf('%') == -1) {
			return value;
		}
		return StringUtils.uriDecode(value, StandardCharsets.UTF_8);
	}

}
