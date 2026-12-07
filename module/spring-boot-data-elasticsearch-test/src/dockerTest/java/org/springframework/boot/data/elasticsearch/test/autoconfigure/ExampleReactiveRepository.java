/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.elasticsearch.test.autoconfigure;

import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;

/**
 * Example reactive repository used with
 * {@link DataElasticsearchTest @DataElasticsearchTest} tests.
 *
 * @author Eddú Meléndez
 */
interface ExampleReactiveRepository extends ReactiveElasticsearchRepository<ExampleDocument, String> {

}
