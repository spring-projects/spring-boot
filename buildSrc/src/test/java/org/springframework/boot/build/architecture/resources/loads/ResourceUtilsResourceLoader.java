/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.build.architecture.resources.loads;

import java.io.FileNotFoundException;

import org.springframework.util.ResourceUtils;

public class ResourceUtilsResourceLoader {

	void getResource() throws FileNotFoundException {
		ResourceUtils.getURL("gradle.properties");
	}

}
