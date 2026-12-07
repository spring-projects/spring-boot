/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.data.couchbase;

import org.springframework.data.couchbase.repository.ReactiveCouchbaseRepository;

interface SampleReactiveRepository extends ReactiveCouchbaseRepository<SampleDocument, String> {

}
