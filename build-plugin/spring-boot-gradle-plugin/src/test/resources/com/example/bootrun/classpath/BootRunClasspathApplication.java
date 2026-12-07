/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package com.example.bootrun.classpath;

import java.io.File;
import java.lang.management.ManagementFactory;

/**
 * Application used for testing {@code BootRun}'s classpath handling.
 *
 * @author Andy Wilkinson
 */
public class BootRunClasspathApplication {

	protected BootRunClasspathApplication() {

	}

	public static void main(String[] args) {
		System.out.println("Main class name = " + BootRunClasspathApplication.class.getName());
		int i = 1;
		for (String entry : ManagementFactory.getRuntimeMXBean().getClassPath().split(File.pathSeparator)) {
			System.out.println(i++ + ". " + entry);
		}
	}

}
