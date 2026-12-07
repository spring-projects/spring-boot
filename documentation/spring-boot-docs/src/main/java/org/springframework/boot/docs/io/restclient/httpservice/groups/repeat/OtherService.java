/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.restclient.httpservice.groups.repeat;

import java.util.Map;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

public interface OtherService {

	@PostExchange("/other")
	Map<?, ?> other(@RequestBody Map<String, String> message);

}
