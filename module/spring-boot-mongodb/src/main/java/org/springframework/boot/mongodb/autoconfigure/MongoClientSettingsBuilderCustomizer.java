/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.mongodb.autoconfigure;

import com.mongodb.MongoClientSettings.Builder;

/**
 * Callback interface that can be implemented by beans wishing to customize the
 * {@link Builder MongoClientSettings.Builder} to fine-tune its auto-configuration. before
 * it creates a {@link com.mongodb.MongoClientSettings}.
 *
 * @author Mark Paluch
 * @since 4.0.0
 */
@FunctionalInterface
public interface MongoClientSettingsBuilderCustomizer {

	/**
	 * Customize the {@link Builder}.
	 * @param clientSettingsBuilder the builder to customize
	 */
	void customize(Builder clientSettingsBuilder);

}
