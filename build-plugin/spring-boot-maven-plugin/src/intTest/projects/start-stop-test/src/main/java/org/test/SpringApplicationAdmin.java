/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.test;

final class SpringApplicationAdmin implements SpringApplicationAdminMXBean {

	boolean ready;

	boolean shutdownInvoked;

	@Override
	public boolean isReady() {
		System.out.println("isReady: " + this.ready);
		return this.ready;
	}

	@Override
	public void shutdown() {
		this.shutdownInvoked = true;
		System.out.println("Shutdown requested");
	}

}