/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test;

public class SampleApplication {

	public static void main(String[] args) {
		String workingDirectory = System.getProperty("user.dir");
		System.out.println(String.format("I haz been run from %s", workingDirectory));
	}

}
