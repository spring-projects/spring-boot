/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.resources.noloads;

import java.net.MalformedURLException;
import java.net.URL;

import org.springframework.util.ResourceUtils;

public class ResourceUtilsWithoutLoading {

	void inspectResourceLocation() throws MalformedURLException {
		ResourceUtils.isUrl("gradle.properties");
		ResourceUtils.isFileURL(new URL("gradle.properties"));
		"test".startsWith(ResourceUtils.FILE_URL_PREFIX);
	}

}
