/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package smoketest.bootstrapregistry.app;

import smoketest.bootstrapregistry.external.svn.SubversionClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Printer {

	Printer(@Value("${svn}") String svn, SubversionClient subversionClient) {
		System.out.println("--- svn " + svn);
		System.out.println("--- client " + subversionClient.getClass().getName());
	}

}
