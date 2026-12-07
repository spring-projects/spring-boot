/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test;

public class SampleApplication {

	public static void main(String[] args) {

		Class<?> appContext = null;
		try {
			appContext = Class.forName("org.springframework.context.ApplicationContext");
		}
		catch (ClassNotFoundException e) {
			throw new IllegalStateException("Test dependencies not added to classpath", e);
		}
		System.out.println("I haz been run");
	}

}
