/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.info;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link JavaInfo}.
 *
 * @author Jonatan Ivanov
 * @author Stephane Nicoll
 */
class JavaInfoTests {

	@Test
	void javaInfoIsAvailable() {
		JavaInfo javaInfo = new JavaInfo();
		assertThat(javaInfo.getVersion()).isEqualTo(System.getProperty("java.version"));
		assertThat(javaInfo.getVendor()).satisfies((vendorInfo) -> {
			assertThat(vendorInfo.getName()).isEqualTo(System.getProperty("java.vendor"));
			assertThat(vendorInfo.getVersion()).isEqualTo(System.getProperty("java.vendor.version"));
		});
		assertThat(javaInfo.getRuntime()).satisfies((jreInfo) -> {
			assertThat(jreInfo.getName()).isEqualTo(System.getProperty("java.runtime.name"));
			assertThat(jreInfo.getVersion()).isEqualTo(System.getProperty("java.runtime.version"));
		});
		assertThat(javaInfo.getJvm()).satisfies((jvmInfo) -> {
			assertThat(jvmInfo.getName()).isEqualTo(System.getProperty("java.vm.name"));
			assertThat(jvmInfo.getVendor()).isEqualTo(System.getProperty("java.vm.vendor"));
			assertThat(jvmInfo.getVersion()).isEqualTo(System.getProperty("java.vm.version"));
		});
	}

}
