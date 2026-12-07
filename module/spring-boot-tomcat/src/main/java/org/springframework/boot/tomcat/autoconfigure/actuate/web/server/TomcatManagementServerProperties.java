/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.tomcat.autoconfigure.actuate.web.server;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties for a Tomcat-based management server.
 *
 * @author Moritz Halbritter
 * @since 4.0.0
 */
@ConfigurationProperties("management.server.tomcat")
public class TomcatManagementServerProperties {

	private final Accesslog accesslog = new Accesslog();

	public Accesslog getAccesslog() {
		return this.accesslog;
	}

	public static class Accesslog {

		/**
		 * Management log file name prefix.
		 */
		private String prefix = "management_";

		public String getPrefix() {
			return this.prefix;
		}

		public void setPrefix(String prefix) {
			this.prefix = prefix;
		}

	}

}
