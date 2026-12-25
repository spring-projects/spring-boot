/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.activemq.testcontainers;

import org.jspecify.annotations.Nullable;
import org.testcontainers.activemq.ActiveMQContainer;

import org.springframework.boot.activemq.autoconfigure.ActiveMQConnectionDetails;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionDetailsFactory;
import org.springframework.boot.testcontainers.service.connection.ContainerConnectionSource;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

/**
 * {@link ContainerConnectionDetailsFactory} to create {@link ActiveMQConnectionDetails} *
 * from a {@link ServiceConnection @ServiceConnection}-annotated
 * {@link ActiveMQContainer}.
 *
 * @author Eddú Meléndez
 */
class ActiveMQClassicContainerConnectionDetailsFactory
		extends ContainerConnectionDetailsFactory<ActiveMQContainer, ActiveMQConnectionDetails> {

	@Override
	protected ActiveMQConnectionDetails getContainerConnectionDetails(
			ContainerConnectionSource<ActiveMQContainer> source) {
		return new ActiveMQContainerConnectionDetails(source);
	}

	private static final class ActiveMQContainerConnectionDetails extends ContainerConnectionDetails<ActiveMQContainer>
			implements ActiveMQConnectionDetails {

		private ActiveMQContainerConnectionDetails(ContainerConnectionSource<ActiveMQContainer> source) {
			super(source);
		}

		@Override
		public String getBrokerUrl() {
			String brokerUrl = getContainer().getBrokerUrl();
			return (getSslBundle() != null) ? brokerUrl.replaceFirst("^tcp://", "ssl://") : brokerUrl;
		}

		@Override
		public String getUser() {
			return getContainer().getUser();
		}

		@Override
		public String getPassword() {
			return getContainer().getPassword();
		}

		@Override
		public @Nullable SslBundle getSslBundle() {
			return super.getSslBundle();
		}

	}

}
