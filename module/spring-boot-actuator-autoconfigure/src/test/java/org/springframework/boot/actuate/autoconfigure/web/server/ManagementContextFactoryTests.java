/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.actuate.autoconfigure.web.server;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import org.springframework.boot.WebApplicationType;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link ManagementContextFactory}.
 *
 * @author Manthan Sharma
 */
@SuppressWarnings("NullAway")
class ManagementContextFactoryTests {

	@Test
	void forAotWhenWebApplicationTypeIsNullThrowsException() {
		assertThatIllegalArgumentException().isThrownBy(() -> ManagementContextFactory.forAot(null, (context) -> {
		})).withMessage("'webApplicationType' must not be null");
	}

	@Test
	void forAotWhenApplicationContextInitializerIsNullThrowsException() {
		assertThatIllegalArgumentException()
			.isThrownBy(() -> ManagementContextFactory.forAot(WebApplicationType.SERVLET, null))
			.withMessage("'applicationContextInitializer' must not be null");
	}

	@Test
	void forAotConfiguresWebApplicationTypeAndInitializer() {
		AtomicBoolean initialized = new AtomicBoolean();
		ApplicationContextInitializer<ConfigurableApplicationContext> initializer = (context) -> initialized.set(true);
		ManagementContextFactory factory = ManagementContextFactory.forAot(WebApplicationType.SERVLET, initializer);
		assertThat(factory.getWebApplicationType()).isEqualTo(WebApplicationType.SERVLET);
		assertThat(factory.getApplicationContextInitializer()).isSameAs(initializer);
		try (GenericApplicationContext parent = new GenericApplicationContext();
				GenericApplicationContext managementContext = new GenericApplicationContext()) {
			factory.registerWebServerFactoryBeans(parent, managementContext, null);
		}
		assertThat(initialized).isTrue();
	}

}
