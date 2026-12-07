/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.data.mongodb.autoconfigure;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions.BigDecimalRepresentation;

/**
 * Configuration properties for Spring Data MongoDB.
 *
 * @author Andy Wilkinson
 * @since 4.0.0
 */
@ConfigurationProperties("spring.data.mongodb")
public class DataMongoProperties {

	/**
	 * Whether to enable auto-index creation.
	 */
	private @Nullable Boolean autoIndexCreation;

	/**
	 * Fully qualified name of the FieldNamingStrategy to use.
	 */
	private @Nullable Class<?> fieldNamingStrategy;

	private final Gridfs gridfs = new Gridfs();

	private final Representation representation = new Representation();

	public @Nullable Boolean isAutoIndexCreation() {
		return this.autoIndexCreation;
	}

	public void setAutoIndexCreation(@Nullable Boolean autoIndexCreation) {
		this.autoIndexCreation = autoIndexCreation;
	}

	public @Nullable Class<?> getFieldNamingStrategy() {
		return this.fieldNamingStrategy;
	}

	public void setFieldNamingStrategy(@Nullable Class<?> fieldNamingStrategy) {
		this.fieldNamingStrategy = fieldNamingStrategy;
	}

	public Gridfs getGridfs() {
		return this.gridfs;
	}

	public Representation getRepresentation() {
		return this.representation;
	}

	public static class Gridfs {

		/**
		 * GridFS database name.
		 */
		private @Nullable String database;

		/**
		 * GridFS bucket name.
		 */
		private @Nullable String bucket;

		public @Nullable String getDatabase() {
			return this.database;
		}

		public void setDatabase(@Nullable String database) {
			this.database = database;
		}

		public @Nullable String getBucket() {
			return this.bucket;
		}

		public void setBucket(@Nullable String bucket) {
			this.bucket = bucket;
		}

	}

	public static class Representation {

		/**
		 * Representation to use when converting a BigDecimal.
		 */
		private @Nullable BigDecimalRepresentation bigDecimal = BigDecimalRepresentation.UNSPECIFIED;

		public @Nullable BigDecimalRepresentation getBigDecimal() {
			return this.bigDecimal;
		}

		public void setBigDecimal(@Nullable BigDecimalRepresentation bigDecimal) {
			this.bigDecimal = bigDecimal;
		}

	}

}
