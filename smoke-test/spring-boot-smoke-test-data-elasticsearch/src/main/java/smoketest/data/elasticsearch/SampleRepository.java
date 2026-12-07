/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.elasticsearch;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * Sample repository.
 *
 * @author Moritz Halbritter
 */
interface SampleRepository extends ElasticsearchRepository<SampleDocument, String> {

}
