/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.web.exchanges;

import java.util.List;

/**
 * A repository for {@link HttpExchange} instances.
 *
 * @author Dave Syer
 * @author Andy Wilkinson
 * @since 3.0.0
 */
public interface HttpExchangeRepository {

	/**
	 * Find all {@link HttpExchange} instances contained in the repository.
	 * @return all contained HTTP exchanges
	 */
	List<HttpExchange> findAll();

	/**
	 * Adds an {@link HttpExchange} instance to the repository.
	 * @param httpExchange the HTTP exchange to add
	 */
	void add(HttpExchange httpExchange);

}
