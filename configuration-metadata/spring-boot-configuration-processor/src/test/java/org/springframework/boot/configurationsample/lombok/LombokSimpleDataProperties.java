/*
 * Copyright 2012-present the original author or authors.
 */

package org.springframework.boot.configurationsample.lombok;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Configuration properties using lombok @Data.
 *
 * @author Stephane Nicoll
 */
@Data
@TestConfigurationProperties("data")
@SuppressWarnings("unused")
public class LombokSimpleDataProperties {

	private final String id = "super-id";

	private static final List<String> defaults = List.of("sample");

	/**
	 * Name description.
	 */
	private String name;

	private String description;

	private Integer counter;

	@Deprecated
	private Integer number = 0;

	private final List<String> items = new ArrayList<>();

	private final String ignored = "foo";

}
