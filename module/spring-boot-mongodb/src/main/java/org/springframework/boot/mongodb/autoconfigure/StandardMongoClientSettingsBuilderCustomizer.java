/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mongodb.autoconfigure;

import com.mongodb.MongoClientSettings;
import com.mongodb.connection.SslSettings;
import org.bson.UuidRepresentation;

import org.springframework.boot.ssl.SslBundle;
import org.springframework.core.Ordered;
import org.springframework.util.Assert;

/**
 * A {@link MongoClientSettingsBuilderCustomizer} that applies standard settings to a
 * {@link MongoClientSettings}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @since 4.0.0
 */
public class StandardMongoClientSettingsBuilderCustomizer implements MongoClientSettingsBuilderCustomizer, Ordered {

	private final UuidRepresentation uuidRepresentation;

	private final MongoConnectionDetails connectionDetails;

	private int order;

	public StandardMongoClientSettingsBuilderCustomizer(MongoConnectionDetails connectionDetails,
			UuidRepresentation uuidRepresentation) {
		this.connectionDetails = connectionDetails;
		this.uuidRepresentation = uuidRepresentation;
	}

	@Override
	public void customize(MongoClientSettings.Builder settingsBuilder) {
		settingsBuilder.uuidRepresentation(this.uuidRepresentation);
		settingsBuilder.applyConnectionString(this.connectionDetails.getConnectionString());
		settingsBuilder.applyToSslSettings(this::configureSslIfNeeded);
	}

	private void configureSslIfNeeded(SslSettings.Builder settings) {
		SslBundle sslBundle = this.connectionDetails.getSslBundle();
		if (sslBundle != null) {
			settings.enabled(true);
			Assert.state(!sslBundle.getOptions().isSpecified(), "SSL options cannot be specified with MongoDB");
			settings.context(sslBundle.createSslContext());
		}
	}

	@Override
	public int getOrder() {
		return this.order;
	}

	/**
	 * Set the order value of this object.
	 * @param order the new order value
	 * @see #getOrder()
	 */
	public void setOrder(int order) {
		this.order = order;
	}

}
