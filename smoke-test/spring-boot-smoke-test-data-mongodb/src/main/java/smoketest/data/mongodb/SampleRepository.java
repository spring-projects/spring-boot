/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

interface SampleRepository extends MongoRepository<SampleDocument, String> {

}
