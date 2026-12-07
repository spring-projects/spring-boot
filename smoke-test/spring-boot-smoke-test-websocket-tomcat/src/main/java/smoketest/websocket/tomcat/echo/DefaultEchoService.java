/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.websocket.tomcat.echo;

import org.jspecify.annotations.Nullable;

public class DefaultEchoService implements EchoService {

	private final String echoFormat;

	public DefaultEchoService(@Nullable String echoFormat) {
		this.echoFormat = (echoFormat != null) ? echoFormat : "%s";
	}

	@Override
	public String getMessage(String message) {
		return String.format(this.echoFormat, message);
	}

}
