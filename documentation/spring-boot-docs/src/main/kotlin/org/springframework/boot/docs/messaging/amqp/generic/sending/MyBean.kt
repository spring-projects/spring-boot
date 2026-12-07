/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.messaging.amqp.generic.sending

import org.springframework.amqp.client.AmqpClient
import org.springframework.stereotype.Component

@Component
class MyBean(private val amqpClient: AmqpClient) {

	// @fold:on // ...
	fun someOtherMethod(msg: String) {
		amqpClient.to("/queues/test").body(msg).send()
	}
	// @fold:off

}

