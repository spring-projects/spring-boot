/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jms.health;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.springframework.boot.convert.DurationStyle;
import org.springframework.boot.health.contributor.AbstractHealthIndicator;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.core.log.LogMessage;
import org.springframework.util.Assert;

/**
 * {@link HealthIndicator} for a JMS {@link ConnectionFactory}.
 *
 * @author Stephane Nicoll
 * @author Venkata Naga Sai Srikanth Gollapudi
 * @since 4.0.0
 */
public class JmsHealthIndicator extends AbstractHealthIndicator {

	/**
	 * Default timeout to use when starting a connection for the health check.
	 */
	public static final Duration DEFAULT_START_TIMEOUT = Duration.ofSeconds(5);

	private final Log logger = LogFactory.getLog(JmsHealthIndicator.class);

	private final ConnectionFactory connectionFactory;

	private final Duration startTimeout;

	/**
	 * Create a new {@link JmsHealthIndicator} instance with a
	 * {@linkplain #DEFAULT_START_TIMEOUT default} start timeout.
	 * @param connectionFactory the connection factory to use
	 */
	public JmsHealthIndicator(ConnectionFactory connectionFactory) {
		this(connectionFactory, DEFAULT_START_TIMEOUT);
	}

	/**
	 * Create a new {@link JmsHealthIndicator} instance with the given
	 * {@code startTimeout}.
	 * @param connectionFactory the connection factory to use
	 * @param startTimeout timeout to use when starting a connection for the health check
	 * @since 4.2.0
	 */
	public JmsHealthIndicator(ConnectionFactory connectionFactory, Duration startTimeout) {
		super("JMS health check failed");
		Assert.notNull(startTimeout, "'startTimeout' must not be null");
		Assert.isTrue(startTimeout.compareTo(Duration.ZERO) > 0, "'startTimeout' must be greater than 0");
		this.connectionFactory = connectionFactory;
		this.startTimeout = startTimeout;
	}

	@Override
	protected void doHealthCheck(Health.Builder builder) throws Exception {
		try (Connection connection = this.connectionFactory.createConnection()) {
			new MonitoredConnection(connection).start();
			builder.up().withDetail("provider", connection.getMetaData().getJMSProviderName());
		}
	}

	private final class MonitoredConnection {

		private final CountDownLatch latch = new CountDownLatch(1);

		private final Connection connection;

		MonitoredConnection(Connection connection) {
			this.connection = connection;
		}

		void start() throws JMSException {
			Thread watchdog = new Thread(() -> {
				try {
					Duration startTimeout1 = JmsHealthIndicator.this.startTimeout;
					if (!this.latch.await(startTimeout1.toNanos(), TimeUnit.NANOSECONDS)) {
						JmsHealthIndicator.this.logger
							.warn(LogMessage.format("Connection failed to start within %s and will be closed.",
									DurationStyle.SIMPLE.print(startTimeout1)));
						closeConnection();
					}
				}
				catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				}
			}, "jms-health-indicator");
			watchdog.setDaemon(true);
			watchdog.start();
			try {
				this.connection.start();
			}
			finally {
				this.latch.countDown();
			}
		}

		private void closeConnection() {
			try {
				this.connection.close();
			}
			catch (Exception ex) {
				// Continue
			}
		}

	}

}
