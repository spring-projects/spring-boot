/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.rsocket;

import reactor.core.publisher.Mono;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ProjectController {

	@MessageMapping("find.project.{name}")
	public Mono<Project> findProject(@DestinationVariable String name) {
		return Mono.just(new Project(name));
	}

}
