/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.configurationsample.deprecation;

import org.apache.commons.dbcp2.BasicDataSource;

import org.springframework.boot.configurationsample.TestConfigurationProperties;

/**
 * Test configuration for DBCP2 {@link BasicDataSource}.
 *
 * @author Moritz Halbritter
 */
public class Dbcp2Configuration {

	@TestConfigurationProperties("spring.datasource.dbcp2")
	BasicDataSource basicDataSource() {
		return new BasicDataSource();
	}

}
