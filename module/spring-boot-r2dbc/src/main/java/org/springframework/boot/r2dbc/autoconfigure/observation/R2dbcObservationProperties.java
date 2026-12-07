/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc.autoconfigure.observation;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for R2DBC observability.
 *
 * @author Moritz Halbritter
 * @since 4.0.0
 */
@ConfigurationProperties("management.observations.r2dbc")
public class R2dbcObservationProperties {

	/**
	 * Whether to tag actual query parameter values.
	 */
	private boolean includeParameterValues;

	public boolean isIncludeParameterValues() {
		return this.includeParameterValues;
	}

	public void setIncludeParameterValues(boolean includeParameterValues) {
		this.includeParameterValues = includeParameterValues;
	}

}
