/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.testcontainers.service.connection;

import org.springframework.boot.autoconfigure.service.connection.ConnectionDetails;

public interface DatabaseConnectionDetails extends ConnectionDetails {

	String getJdbcUrl();

}
