/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.r2dbc.docker.compose;

/**
 * Enumeration of supported Oracle containers.
 *
 * @author Andy Wilkinson
 */
enum OracleContainer {

	FREE("gvenzl/oracle-free", "freepdb1"),

	XE("gvenzl/oracle-xe", "xepdb1");

	private final String imageName;

	private final String defaultDatabase;

	OracleContainer(String imageName, String defaultDatabase) {
		this.imageName = imageName;
		this.defaultDatabase = defaultDatabase;
	}

	String getImageName() {
		return this.imageName;
	}

	String getDefaultDatabase() {
		return this.defaultDatabase;
	}

}
