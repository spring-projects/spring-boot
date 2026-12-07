/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.livereload;

import java.io.IOException;

/**
 * Exception throw when the client closes the connection.
 *
 * @author Phillip Webb
 */
class ConnectionClosedException extends IOException {

	ConnectionClosedException() {
		super("Connection closed");
	}

}
