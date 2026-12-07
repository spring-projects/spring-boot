/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.zipkin.autoconfigure;

/**
 * Adapts {@link ZipkinProperties} to {@link ZipkinConnectionDetails}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 */
class PropertiesZipkinConnectionDetails implements ZipkinConnectionDetails {

	private final ZipkinProperties properties;

	PropertiesZipkinConnectionDetails(ZipkinProperties properties) {
		this.properties = properties;
	}

	@Override
	public String getSpanEndpoint() {
		return this.properties.getEndpoint();
	}

}
