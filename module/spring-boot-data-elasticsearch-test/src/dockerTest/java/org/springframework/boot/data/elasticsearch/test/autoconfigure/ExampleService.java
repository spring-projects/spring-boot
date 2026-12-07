/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.elasticsearch.test.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.stereotype.Service;

/**
 * Example service used with {@link DataElasticsearchTest @DataElasticsearchTest} tests.
 *
 * @author Eddú Meléndez
 */
@Service
public class ExampleService {

	private final ElasticsearchTemplate elasticsearchTemplate;

	public ExampleService(ElasticsearchTemplate elasticsearchRestTemplate) {
		this.elasticsearchTemplate = elasticsearchRestTemplate;
	}

	public @Nullable ExampleDocument findById(String id) {
		return this.elasticsearchTemplate.get(id, ExampleDocument.class);
	}

}
