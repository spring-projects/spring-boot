/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.rabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

public class Sender {

	@Autowired
	private RabbitTemplate rabbitTemplate;

	public void send(String message) {
		this.rabbitTemplate.convertAndSend("foo", message);
	}

}
