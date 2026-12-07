/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.pulsar.autoconfigure;

/**
 * Adapts {@link PulsarProperties} to {@link PulsarConnectionDetails}.
 *
 * @author Chris Bono
 */
@SuppressWarnings("removal")
class PropertiesPulsarConnectionDetails implements PulsarConnectionDetails {

	private final PulsarProperties pulsarProperties;

	PropertiesPulsarConnectionDetails(PulsarProperties pulsarProperties) {
		this.pulsarProperties = pulsarProperties;
	}

	@Override
	public String getBrokerUrl() {
		return this.pulsarProperties.getClient().getServiceUrl();
	}

	@Override
	public String getAdminUrl() {
		return this.pulsarProperties.getAdmin().getServiceUrl();
	}

}
