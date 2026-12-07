/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.kafka.autoconfigure;

import org.springframework.kafka.core.DefaultKafkaProducerFactory;

/**
 * Callback interface for customizing {@code DefaultKafkaProducerFactory} beans.
 *
 * @author Stephane Nicoll
 * @since 4.0.0
 */
@FunctionalInterface
public interface DefaultKafkaProducerFactoryCustomizer {

	/**
	 * Customize the {@link DefaultKafkaProducerFactory}.
	 * @param producerFactory the producer factory to customize
	 */
	void customize(DefaultKafkaProducerFactory<?, ?> producerFactory);

}
