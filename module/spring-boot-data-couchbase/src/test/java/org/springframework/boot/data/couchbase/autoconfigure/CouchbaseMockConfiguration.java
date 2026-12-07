/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.couchbase.autoconfigure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.couchbase.CouchbaseClientFactory;

import static org.mockito.Mockito.mock;

/**
 * Test configuration that mocks access to Couchbase.
 *
 * @author Stephane Nicoll
 */
@Configuration(proxyBeanMethods = false)
class CouchbaseMockConfiguration {

	@Bean
	CouchbaseClientFactory couchbaseClientFactory() {
		return mock(CouchbaseClientFactory.class);
	}

}
