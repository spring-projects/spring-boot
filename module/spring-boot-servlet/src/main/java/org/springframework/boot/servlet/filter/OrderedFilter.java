/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.servlet.filter;

import jakarta.servlet.Filter;

import org.springframework.core.Ordered;

/**
 * An {@link Ordered} {@link jakarta.servlet.Filter}.
 *
 * @author Phillip Webb
 * @since 4.0.0
 */
public interface OrderedFilter extends Filter, Ordered {

	/**
	 * Filters that wrap the servlet request should be ordered less than or equal to this.
	 */
	int REQUEST_WRAPPER_FILTER_MAX_ORDER = 0;

}
