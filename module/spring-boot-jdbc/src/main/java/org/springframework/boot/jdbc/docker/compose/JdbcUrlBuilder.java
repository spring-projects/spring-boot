/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.jdbc.docker.compose;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.UnaryOperator;

import org.jspecify.annotations.Nullable;

import org.springframework.boot.docker.compose.core.RunningService;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * Utility used to build a JDBC URL for a {@link RunningService}.
 *
 * @author Moritz Halbritter
 * @author Andy Wilkinson
 * @author Phillip Webb
 * @author Yu Xia
 */
class JdbcUrlBuilder {

	private static final String PARAMETERS_LABEL = "org.springframework.boot.jdbc.parameters";

	private final String driverProtocol;

	private final int containerPort;

	private final Encoding encoding;

	/**
	 * Create a new {@link JdbcUrlBuilder} instance.
	 * @param driverProtocol the driver protocol
	 * @param containerPort the source container port
	 */
	JdbcUrlBuilder(String driverProtocol, int containerPort) {
		this(driverProtocol, containerPort, Encoding.NONE);
	}

	/**
	 * Create a new {@link JdbcUrlBuilder} instance.
	 * @param driverProtocol the driver protocol
	 * @param containerPort the source container port
	 * @param encoding the encoding to apply
	 */
	JdbcUrlBuilder(String driverProtocol, int containerPort, Encoding encoding) {
		Assert.notNull(driverProtocol, "'driverProtocol' must not be null");
		this.driverProtocol = driverProtocol;
		this.containerPort = containerPort;
		this.encoding = encoding;
	}

	/**
	 * Build a JDBC URL for the given {@link RunningService}.
	 * @param service the running service
	 * @return a new JDBC URL
	 */
	String build(RunningService service) {
		return build(service, null);
	}

	/**
	 * Build a JDBC URL for the given {@link RunningService} and database.
	 * @param service the running service
	 * @param database the database to connect to
	 * @return a new JDBC URL
	 */
	String build(RunningService service, @Nullable String database) {
		return urlFor(service, database);
	}

	private String urlFor(RunningService service, @Nullable String database) {
		Assert.notNull(service, "'service' must not be null");
		StringBuilder url = new StringBuilder("jdbc:%s://%s:%d".formatted(this.driverProtocol, service.host(),
				service.ports().getTcp(this.containerPort)));
		if (StringUtils.hasLength(database)) {
			url.append("/");
			url.append(this.encoding.apply(database));
		}
		String parameters = getParameters(service);
		if (StringUtils.hasLength(parameters)) {
			appendParameters(url, parameters);
		}
		return url.toString();
	}

	/**
	 * Appends to the given {@code url} the given {@code parameters}.
	 * <p>
	 * The default implementation appends a {@code ?} followed by the {@code parameters}.
	 * @param url the url
	 * @param parameters the parameters
	 */
	protected void appendParameters(StringBuilder url, String parameters) {
		url.append("?").append(parameters);
	}

	private @Nullable String getParameters(RunningService service) {
		return service.labels().get(PARAMETERS_LABEL);
	}

	/**
	 * Encoding Strategies.
	 */
	enum Encoding {

		/**
		 * Do not apply any encoding.
		 */
		NONE((value) -> value),

		/**
		 * URL encode elements.
		 */
		URL((value) -> URLEncoder.encode(value, StandardCharsets.UTF_8)),

		/**
		 * URL encode elements and additionally encode {@code "+"} to {@code "%20"}.
		 */
		URL_PLUS((value) -> URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20"));

		Encoding(UnaryOperator<String> encoder) {
			this.encoder = encoder;
		}

		private final UnaryOperator<String> encoder;

		String apply(String value) {
			return this.encoder.apply(value);
		}

	}

}
