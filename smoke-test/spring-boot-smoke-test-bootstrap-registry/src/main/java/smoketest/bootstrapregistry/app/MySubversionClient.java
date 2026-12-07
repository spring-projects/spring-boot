/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.bootstrapregistry.app;

import org.jspecify.annotations.Nullable;
import smoketest.bootstrapregistry.external.svn.SubversionClient;
import smoketest.bootstrapregistry.external.svn.SubversionServerCertificate;

public class MySubversionClient extends SubversionClient {

	public MySubversionClient(@Nullable SubversionServerCertificate serverCertificate) {
		super(serverCertificate);
	}

	@Override
	public String load(String location) {
		return "my-" + super.load(location);
	}

}
