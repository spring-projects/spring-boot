/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.jackson2.mixed;

import java.util.List;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

/**
 * Names endpoint.
 *
 * @author Andy Wilkinson
 */
@Component
@Endpoint(id = "names")
public class NamesEndpoint {

	@ReadOperation
	List<Name> names() {
		return List.of(new Name("Spring", "Boot"));
	}

}
