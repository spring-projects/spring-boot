/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package com.example.bootrun.jvmargs;

import java.lang.management.ManagementFactory;

/**
 * Application used for testing {@code BootRun}'s JVM argument handling.
 *
 * @author Andy Wilkinson
 */
public class BootRunJvmArgsApplication {

	protected BootRunJvmArgsApplication() {

	}

	public static void main(String[] args) {
		int i = 1;
		for (String entry : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
			System.out.println(i++ + ". " + entry);
		}
	}

}
