/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.tools.layer;

import org.springframework.util.AntPathMatcher;
import org.springframework.util.Assert;

/**
 * {@link ContentFilter} that matches application items based on an Ant-style path
 * pattern.
 *
 * @author Madhura Bhave
 * @author Phillip Webb
 * @since 2.3.0
 */
public class ApplicationContentFilter implements ContentFilter<String> {

	private static final AntPathMatcher MATCHER = new AntPathMatcher();

	private final String pattern;

	public ApplicationContentFilter(String pattern) {
		Assert.hasText(pattern, "'pattern' must not be empty");
		this.pattern = pattern;
	}

	@Override
	public boolean matches(String path) {
		return MATCHER.match(this.pattern, path);
	}

}
