/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.messaging.amqp.generic.receiving.custom;

import org.springframework.amqp.client.annotation.AmqpListener;
import org.springframework.stereotype.Component;

@Component
public class MyBean {

	@AmqpListener(addresses = "/queues/someQueue", containerFactory = "myFactory")
	public void processMessage(String content) {
		// ...
	}

}
