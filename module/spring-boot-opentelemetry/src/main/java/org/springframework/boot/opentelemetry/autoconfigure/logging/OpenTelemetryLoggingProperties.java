/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.opentelemetry.autoconfigure.logging;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for logging with OpenTelemetry.
 *
 * @author Moritz Halbritter
 * @since 4.1.0
 */
@ConfigurationProperties("management.opentelemetry.logging")
public class OpenTelemetryLoggingProperties {

	/**
	 * Logs export configuration.
	 */
	private final Export export = new Export();

	/**
	 * Log limits configuration.
	 */
	private final Limits limits = new Limits();

	public Export getExport() {
		return this.export;
	}

	public Limits getLimits() {
		return this.limits;
	}

	public static class Export {

		/**
		 * Maximum time an export will be allowed to run before being cancelled.
		 */
		private Duration timeout = Duration.ofSeconds(30);

		/**
		 * Maximum batch size for each export. This must be less than or equal to
		 * 'maxQueueSize'.
		 */
		private int maxBatchSize = 512;

		/**
		 * Maximum number of logs that are kept in the queue before they will be dropped.
		 */
		private int maxQueueSize = 2048;

		/**
		 * The delay interval between two consecutive exports.
		 */
		private Duration scheduleDelay = Duration.ofSeconds(1);

		public Duration getTimeout() {
			return this.timeout;
		}

		public void setTimeout(Duration timeout) {
			this.timeout = timeout;
		}

		public int getMaxBatchSize() {
			return this.maxBatchSize;
		}

		public void setMaxBatchSize(int maxBatchSize) {
			this.maxBatchSize = maxBatchSize;
		}

		public int getMaxQueueSize() {
			return this.maxQueueSize;
		}

		public void setMaxQueueSize(int maxQueueSize) {
			this.maxQueueSize = maxQueueSize;
		}

		public Duration getScheduleDelay() {
			return this.scheduleDelay;
		}

		public void setScheduleDelay(Duration scheduleDelay) {
			this.scheduleDelay = scheduleDelay;
		}

	}

	/**
	 * Log limits.
	 */
	public static class Limits {

		/**
		 * Maximum number of characters for string attribute values.
		 */
		private int maxAttributeValueLength = Integer.MAX_VALUE;

		/**
		 * Maximum number of attributes per log record.
		 */
		private int maxAttributes = 128;

		public int getMaxAttributeValueLength() {
			return this.maxAttributeValueLength;
		}

		public void setMaxAttributeValueLength(int maxAttributeValueLength) {
			this.maxAttributeValueLength = maxAttributeValueLength;
		}

		public int getMaxAttributes() {
			return this.maxAttributes;
		}

		public void setMaxAttributes(int maxAttributes) {
			this.maxAttributes = maxAttributes;
		}

	}

}
