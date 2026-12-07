/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.messaging.jms.receiving.custom

import jakarta.jms.Message
import jakarta.jms.Session
import org.springframework.jms.support.converter.MessageConverter

internal class MyMessageConverter : MessageConverter {

	override fun toMessage(`object`: Any, session: Session): Message {
		return session.createObjectMessage()
	}

	override fun fromMessage(message: Message): Any {
		return Any()
	}

}

