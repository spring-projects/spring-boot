/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.url.encode;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

class UrlEncodeWithStringEncoding {

	void exampleMethod() throws UnsupportedEncodingException {
		URLEncoder.encode("https://example.com", "UTF-8");
	}

}
