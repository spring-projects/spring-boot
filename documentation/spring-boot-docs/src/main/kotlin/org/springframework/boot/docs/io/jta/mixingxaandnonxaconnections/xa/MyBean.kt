/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.docs.io.jta.mixingxaandnonxaconnections.xa

import jakarta.jms.ConnectionFactory
import org.springframework.beans.factory.annotation.Qualifier

@Suppress("UNUSED_PARAMETER")
class MyBean(@Qualifier("xaJmsConnectionFactory") connectionFactory: ConnectionFactory?)

