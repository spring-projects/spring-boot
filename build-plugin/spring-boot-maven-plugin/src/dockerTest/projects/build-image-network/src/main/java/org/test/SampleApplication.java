/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test;

public class SampleApplication {

	public static void main(String[] args) throws Exception {
		System.out.println("Launched");
		synchronized(args) {
			args.wait(); // Prevent exit"
		}
	}

}
