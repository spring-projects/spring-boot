/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.loader.tools.sample;

/**
 * Sample class with a main method.
 *
 * @author Phillip Webb
 */
public class ClassWithMainMethod {

	public void run() {
		System.out.println("Hello World");
	}

	public static void main(String[] args) {
		new ClassWithMainMethod().run();
	}

}
