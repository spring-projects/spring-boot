/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.url.decode;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

class UrlDecodeWithStringEncoding {

	void exampleMethod() throws UnsupportedEncodingException {
		URLDecoder.decode("https://example.com", "UTF-8");
	}

}
