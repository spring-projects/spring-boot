/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.r2dbc.test.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Example entity used with {@link DataR2dbcTest} tests.
 *
 * @author Mark Paluch
 */
@Table
public class Example {

	@Id
	@Nullable String id;

}
