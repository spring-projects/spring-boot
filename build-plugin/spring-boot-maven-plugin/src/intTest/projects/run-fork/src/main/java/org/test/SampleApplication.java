/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test;

import java.io.File;

public class SampleApplication {

	public static void main(String[] args) {
		System.out.println("I haz been run from '" + new File("").getAbsolutePath() + "'");
	}

}
