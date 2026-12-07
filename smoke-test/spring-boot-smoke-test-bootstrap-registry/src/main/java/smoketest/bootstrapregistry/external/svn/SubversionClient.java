/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.bootstrapregistry.external.svn;

import org.jspecify.annotations.Nullable;

/**
 * A client that can connect to a subversion server.
 *
 * @author Phillip Webb
 */
public class SubversionClient {

	private final @Nullable SubversionServerCertificate serverCertificate;

	public SubversionClient(@Nullable SubversionServerCertificate serverCertificate) {
		this.serverCertificate = serverCertificate;
	}

	public String load(String location) {
		return "data from svn / " + location + "[" + this.serverCertificate + "]";
	}

}
