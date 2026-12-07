/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.boot.web.server.reactive.context;

import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.boot.test.http.server.LocalTestWebServer;
import org.springframework.boot.test.http.server.LocalTestWebServer.BaseUriDetails;
import org.springframework.boot.test.http.server.LocalTestWebServer.Scheme;
import org.springframework.boot.web.server.AbstractConfigurableWebServerFactory;
import org.springframework.context.ApplicationContext;

/**
 * {@link LocalTestWebServer} provider for a {@link ReactiveWebServerApplicationContext}.
 *
 * @author Phillip Webb
 */
class ReactiveWebServerApplicationContextLocalTestWebServerProvider implements LocalTestWebServer.Provider {

	private final @Nullable ReactiveWebServerApplicationContext context;

	ReactiveWebServerApplicationContextLocalTestWebServerProvider(ApplicationContext context) {
		this.context = getWebServerApplicationContextIfPossible(context);
	}

	static @Nullable ReactiveWebServerApplicationContext getWebServerApplicationContextIfPossible(
			ApplicationContext context) {
		try {
			return (ReactiveWebServerApplicationContext) context;
		}
		catch (NoClassDefFoundError | ClassCastException ex) {
			return null;
		}
	}

	@Override
	public @Nullable LocalTestWebServer getLocalTestWebServer() {
		if (this.context == null) {
			return null;
		}
		return LocalTestWebServer.of((isSslEnabled(this.context)) ? Scheme.HTTPS : Scheme.HTTP, () -> {
			int port = this.context.getEnvironment().getProperty("local.server.port", Integer.class, 8080);
			String path = this.context.getEnvironment().getProperty("spring.webflux.base-path", "");
			return new BaseUriDetails(port, path);
		});
	}

	private boolean isSslEnabled(ReactiveWebServerApplicationContext context) {
		try {
			AbstractConfigurableWebServerFactory webServerFactory = context
				.getBean(AbstractConfigurableWebServerFactory.class);
			return webServerFactory.getSsl() != null && webServerFactory.getSsl().isEnabled();
		}
		catch (NoSuchBeanDefinitionException ex) {
			return false;
		}
	}

}
