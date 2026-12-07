/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class Producer {

	private final KafkaTemplate<Object, SampleMessage> kafkaTemplate;

	Producer(KafkaTemplate<Object, SampleMessage> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public void send(SampleMessage message) {
		this.kafkaTemplate.send("testTopic", message);
		System.out.println("Sent sample message [" + message + "]");
	}

}
