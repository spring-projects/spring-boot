/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package com.example.bootjar.main;

/**
 * Application used for testing {@code BootRun}'s main class configuration.
 *
 * @author Andy Wilkinson
 */
public class CustomMainClass {

	protected CustomMainClass() {

	}

	public static void main(String[] args) {
		System.out.println(CustomMainClass.class.getName());
	}

}
