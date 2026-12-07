/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.system;

/**
 * Factory to create mock {@link ApplicationPid} instances for testing.
 *
 * @author Phillip Webb
 */
public final class MockApplicationPid {

	private MockApplicationPid() {
	}

	public static ApplicationPid of(long value) {
		return new ApplicationPid(value);
	}

}
