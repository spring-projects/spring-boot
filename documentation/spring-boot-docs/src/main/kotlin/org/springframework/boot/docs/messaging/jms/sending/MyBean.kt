/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.messaging.jms.sending

import org.springframework.jms.core.JmsClient
import org.springframework.stereotype.Component

@Component
class MyBean(private val jmsClient: JmsClient) {

	// @fold:on // ...
	fun someMethod() {
		jmsClient.destination("myQueue").send("hello")
	}
	// @fold:off

}

