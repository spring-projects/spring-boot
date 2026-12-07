/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.amqp;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.amqp.client.annotation.AmqpListener;
import org.springframework.stereotype.Component;

@Component
class Listener {

	private static final Log logger = LogFactory.getLog(Listener.class);

	@AmqpListener(addresses = "/queues/foo")
	void process(String foo) {
		logger.info(foo);
	}

}
