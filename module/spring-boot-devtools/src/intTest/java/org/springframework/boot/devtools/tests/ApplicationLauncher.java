/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.devtools.tests;

import java.io.File;

/**
 * Launches an application with DevTools.
 *
 * @author Andy Wilkinson
 * @author Madhura Bhave
 */
public interface ApplicationLauncher {

	LaunchedApplication launchApplication(JvmLauncher javaLauncher, File serverPortFile) throws Exception;

	LaunchedApplication launchApplication(JvmLauncher jvmLauncher, File serverPortFile, String... additionalArgs)
			throws Exception;

}
