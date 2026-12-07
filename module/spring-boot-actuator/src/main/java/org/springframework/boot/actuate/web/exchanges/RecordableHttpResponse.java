/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.web.exchanges;

import java.util.List;
import java.util.Map;

/**
 * The recordable parts of an HTTP response used when creating an {@link HttpExchange}.
 *
 * @author Andy Wilkinson
 * @since 3.0.0
 * @see RecordableHttpRequest
 */
public interface RecordableHttpResponse {

	/**
	 * The status of the response.
	 * @return the status
	 */
	int getStatus();

	/**
	 * Returns a modifiable copy of the headers of the response.
	 * @return the headers
	 */
	Map<String, List<String>> getHeaders();

}
