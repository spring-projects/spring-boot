/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.couchbase.autoconfigure;

import org.junit.jupiter.api.Test;

import org.springframework.data.couchbase.core.convert.DefaultCouchbaseTypeMapper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link DataCouchbaseProperties}.
 *
 * @author Stephane Nicoll
 */
class DataCouchbasePropertiesTests {

	@Test
	void typeKeyHasConsistentDefault() {
		assertThat(new DataCouchbaseProperties().getTypeKey()).isEqualTo(DefaultCouchbaseTypeMapper.DEFAULT_TYPE_KEY);
	}

}
