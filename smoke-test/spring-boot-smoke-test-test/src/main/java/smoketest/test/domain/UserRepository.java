/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.test.domain;

import org.jspecify.annotations.Nullable;

import org.springframework.data.repository.Repository;

/**
 * Domain repository for {@link User}.
 *
 * @author Phillip Webb
 */
public interface UserRepository extends Repository<User, Long> {

	@Nullable User findByUsername(String username);

}
