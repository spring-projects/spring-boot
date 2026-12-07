/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.hateoas.domain;

import java.util.List;

import org.jspecify.annotations.Nullable;

public interface CustomerRepository {

	List<Customer> findAll();

	@Nullable Customer findOne(Long id);

}
