/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package com.example.bootjar.classpath;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * Application used for testing classpath handling with BootJar.
 *
 * @author Andy Wilkinson
 */
public class BootJarClasspathApplication {

	protected BootJarClasspathApplication() {

	}

	public static void main(String[] args) {
		int i = 1;
		ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
		for (URL url : ((URLClassLoader) classLoader).getURLs()) {
			System.out.println(i++ + ". " + url.getFile());
		}
	}

}
