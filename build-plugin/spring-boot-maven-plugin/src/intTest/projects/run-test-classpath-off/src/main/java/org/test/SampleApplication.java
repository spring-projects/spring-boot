/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test;

public class SampleApplication {

	public static void main(String[] args) {
		try {
			Class.forName("org.springframework.context.ApplicationContext");
			throw new IllegalStateException("Test dependencies should not have been added to classpath");
		}
		catch (ClassNotFoundException e) {
			// OK
		}
		try {
			Class.forName("org.test.SampleTest");
			throw new IllegalStateException("Test classes should not have been added to classpath");
		}
		catch (ClassNotFoundException e) {
			// OK
		}
		System.out.println("I haz been run");
	}

}
